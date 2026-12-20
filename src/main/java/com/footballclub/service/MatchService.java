package com.footballclub.service;

import com.footballclub.dto.LineupForm;
import com.footballclub.dto.MatchForm;
import com.footballclub.entity.*;
import com.footballclub.exception.BusinessValidationException;
import com.footballclub.exception.EntityNotFoundException;
import com.footballclub.repository.MatchRepository;
import com.footballclub.repository.PlayerRepository;
import com.footballclub.repository.StadiumRepository;
import com.footballclub.repository.TeamRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.EnumSet;
import java.util.List;

/** Business logic for matches, results and line-ups. */
@Service
@Transactional(readOnly = true)
public class MatchService {

    private final MatchRepository matchRepository;
    private final TeamRepository teamRepository;
    private final StadiumRepository stadiumRepository;
    private final PlayerRepository playerRepository;

    public MatchService(MatchRepository matchRepository, TeamRepository teamRepository,
                        StadiumRepository stadiumRepository, PlayerRepository playerRepository) {
        this.matchRepository = matchRepository;
        this.teamRepository = teamRepository;
        this.stadiumRepository = stadiumRepository;
        this.playerRepository = playerRepository;
    }

    // ------------------------------------------------------------------
    // Read
    // ------------------------------------------------------------------

    public List<Match> findAll() {
        return matchRepository.findAll(Sort.by(Sort.Direction.DESC, "matchDate"));
    }

    /** Admin list: optional status filter + pagination, newest first. */
    public Page<Match> findPage(MatchStatus status, int page, int size) {
        PageRequest pageable = PageRequest.of(Math.max(page, 0), size, Sort.by(Sort.Direction.DESC, "matchDate"));
        return status == null ? matchRepository.findAll(pageable) : matchRepository.findByStatus(status, pageable);
    }

    public Match findById(Long id) {
        return matchRepository.findById(id).orElseThrow(() -> new EntityNotFoundException("Match", id));
    }

    /** Scheduled, live and postponed matches, soonest first. */
    public List<Match> findUpcoming() {
        return matchRepository.findByStatusInOrderByMatchDateAsc(
                EnumSet.of(MatchStatus.SCHEDULED, MatchStatus.LIVE, MatchStatus.POSTPONED));
    }

    public List<Match> findUpcoming(int limit) {
        return findUpcoming().stream().limit(limit).toList();
    }

    /** Finished matches, newest first. */
    public List<Match> findCompleted() {
        return matchRepository.findByStatusOrderByMatchDateDesc(MatchStatus.FINISHED);
    }

    public List<Match> findByTeam(Long teamId) {
        return matchRepository.findByTeam(teamId);
    }

    // ------------------------------------------------------------------
    // Create / update / delete
    // ------------------------------------------------------------------

    @Transactional
    public Match create(MatchForm form) {
        validateDate(form.getStatus(), form.getMatchDate());
        Team home = findTeam(form.getHomeTeamId());
        Team away = findTeam(form.getAwayTeamId());
        Match match = new Match(home, away, findStadiumOrDefault(form.getStadiumId(), home),
                form.getMatchDate(), form.getCompetition());
        match.updateStatus(form.getStatus(), form.getHomeGoals(), form.getAwayGoals());
        return matchRepository.save(match);
    }

    @Transactional
    public Match update(Long id, MatchForm form) {
        Match match = findById(id);
        boolean dateOrStatusChanged = !form.getMatchDate().equals(match.getMatchDate())
                || form.getStatus() != match.getStatus();
        if (dateOrStatusChanged) {
            validateDate(form.getStatus(), form.getMatchDate());
        }
        Team home = findTeam(form.getHomeTeamId());
        Team away = findTeam(form.getAwayTeamId());
        boolean teamsChanged = !home.equals(match.getHomeTeam()) || !away.equals(match.getAwayTeam());
        if (teamsChanged && !match.getLineup().isEmpty()) {
            throw new BusinessValidationException("Clear the line-up before changing the teams of this match");
        }
        match.schedule(home, away, findStadiumOrDefault(form.getStadiumId(), home),
                form.getMatchDate(), form.getCompetition());
        match.updateStatus(form.getStatus(), form.getHomeGoals(), form.getAwayGoals());
        return match;
    }

    /** Quick action from the admin list / REST: change score and status. */
    @Transactional
    public Match updateResult(Long id, MatchStatus status, Integer homeGoals, Integer awayGoals) {
        Match match = findById(id);
        if (status == MatchStatus.FINISHED && match.getMatchDate().isAfter(LocalDateTime.now())) {
            throw new BusinessValidationException("A match in the future cannot be finished");
        }
        match.updateStatus(status, homeGoals, awayGoals);
        return match;
    }

    /** Changes only the status, keeping the current score. */
    @Transactional
    public Match changeStatus(Long id, MatchStatus status) {
        Match match = findById(id);
        return updateResult(id, status, match.getScore().getHomeGoals(), match.getScore().getAwayGoals());
    }

    @Transactional
    public void delete(Long id) {
        matchRepository.delete(findById(id)); // line-up rows are deleted by cascade
    }

    // ------------------------------------------------------------------
    // Line-up (N:M Match <-> Player)
    // ------------------------------------------------------------------

    @Transactional
    public MatchPlayer addToLineup(Long matchId, LineupForm form) {
        Match match = findById(matchId);
        FootballPlayer player = playerRepository.findById(form.getPlayerId())
                .orElseThrow(() -> new EntityNotFoundException("Player", form.getPlayerId()));
        MatchPlayer entry = match.addToLineup(player, form.isStarter(), form.getMinutesPlayed());
        matchRepository.flush(); // assigns the id of the new line-up row
        return entry;
    }

    @Transactional
    public void removeFromLineup(Long matchId, Long matchPlayerId) {
        findById(matchId).removeFromLineup(matchPlayerId);
    }

    /** Players of both teams that are not yet in the line-up (for the "add player" select). */
    public List<FootballPlayer> findLineupCandidates(Long matchId) {
        Match match = findById(matchId);
        List<FootballPlayer> inLineup = match.getLineup().stream().map(MatchPlayer::getPlayer).toList();
        return playerRepository.findAllByOrderByFullNameAsc().stream()
                .filter(p -> p.getTeam() != null && match.involves(p.getTeam()))
                .filter(p -> !inLineup.contains(p))
                .toList();
    }

    // ------------------------------------------------------------------
    // Helpers
    // ------------------------------------------------------------------

    /** Business rules for the match date. */
    private void validateDate(MatchStatus status, LocalDateTime date) {
        LocalDateTime now = LocalDateTime.now();
        if (status == MatchStatus.SCHEDULED && date.isBefore(now)) {
            throw new BusinessValidationException("A scheduled match must have a date in the future");
        }
        if (status == MatchStatus.FINISHED && date.isAfter(now)) {
            throw new BusinessValidationException("A finished match cannot have a date in the future");
        }
    }

    private Team findTeam(Long id) {
        return teamRepository.findById(id).orElseThrow(() -> new EntityNotFoundException("Team", id));
    }

    /** Uses the chosen stadium, or the home team's stadium when none was chosen. */
    private Stadium findStadiumOrDefault(Long stadiumId, Team home) {
        if (stadiumId == null) {
            return home.getStadium();
        }
        return stadiumRepository.findById(stadiumId)
                .orElseThrow(() -> new EntityNotFoundException("Stadium", stadiumId));
    }
}
