package com.footballclub.service;

import com.footballclub.dto.TeamForm;
import com.footballclub.entity.Coach;
import com.footballclub.entity.FootballPlayer;
import com.footballclub.entity.Stadium;
import com.footballclub.entity.Team;
import com.footballclub.exception.BusinessValidationException;
import com.footballclub.exception.DuplicateEntityException;
import com.footballclub.exception.EntityNotFoundException;
import com.footballclub.repository.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;

/** Business logic for teams, including coach and stadium assignment. */
@Service
@Transactional(readOnly = true)
public class TeamService {

    private final TeamRepository teamRepository;
    private final CoachRepository coachRepository;
    private final StadiumRepository stadiumRepository;
    private final MatchRepository matchRepository;
    private final TransferRepository transferRepository;
    private final MatchPlayerRepository matchPlayerRepository;

    public TeamService(TeamRepository teamRepository, CoachRepository coachRepository,
                       StadiumRepository stadiumRepository, MatchRepository matchRepository,
                       TransferRepository transferRepository, MatchPlayerRepository matchPlayerRepository) {
        this.teamRepository = teamRepository;
        this.coachRepository = coachRepository;
        this.stadiumRepository = stadiumRepository;
        this.matchRepository = matchRepository;
        this.transferRepository = transferRepository;
        this.matchPlayerRepository = matchPlayerRepository;
    }

    public List<Team> findAll() {
        return teamRepository.findAllByOrderByNameAsc();
    }

    public List<Team> search(String query) {
        if (query == null || query.isBlank()) {
            return findAll();
        }
        String q = query.trim();
        return teamRepository.findByNameContainingIgnoreCaseOrCountryContainingIgnoreCaseOrderByNameAsc(q, q);
    }

    public Team findById(Long id) {
        return teamRepository.findById(id).orElseThrow(() -> new EntityNotFoundException("Team", id));
    }

    @Transactional
    public Team create(TeamForm form) {
        if (teamRepository.existsByNameIgnoreCase(form.getName().trim())) {
            throw new DuplicateEntityException("A team named '" + form.getName().trim() + "' already exists");
        }
        Team team = new Team(form.getName(), form.getShortName(), form.getCountry(), form.getFoundedYear(),
                form.getBudget(), form.getPrimaryColor());
        team = teamRepository.save(team);
        assignCoach(team, form.getCoachId());
        assignStadium(team, form.getStadiumId());
        return team;
    }

    @Transactional
    public Team update(Long id, TeamForm form) {
        Team team = findById(id);
        if (teamRepository.existsByNameIgnoreCaseAndIdNot(form.getName().trim(), id)) {
            throw new DuplicateEntityException("A team named '" + form.getName().trim() + "' already exists");
        }
        team.update(form.getName(), form.getShortName(), form.getCountry(), form.getFoundedYear(),
                form.getBudget(), form.getPrimaryColor());
        assignCoach(team, form.getCoachId());
        assignStadium(team, form.getStadiumId());
        return team;
    }

    /**
     * Deletes a team. Its players become free agents.
     * Teams with matches or transfers cannot be deleted - that would destroy history
     * (referential integrity: those rows point to the team with a foreign key).
     */
    @Transactional
    public void delete(Long id) {
        Team team = findById(id);
        long matches = matchRepository.countByTeam(id);
        long transfers = transferRepository.countByTeam(id);
        long appearances = matchPlayerRepository.countByTeamAtMatchId(id);
        if (matches > 0 || transfers > 0 || appearances > 0) {
            throw new BusinessValidationException(String.format(
                    "%s cannot be deleted: it has %d match(es) and %d transfer(s) in the history. "
                            + "Delete those first.", team.getName(), matches, transfers));
        }
        for (FootballPlayer player : new ArrayList<>(team.getPlayers())) {
            team.removePlayer(player);
        }
        team.setCoach(null);
        team.setStadium(null);
        teamRepository.delete(team);
    }

    /** Assigns a coach to a team (null removes the current coach). */
    @Transactional
    public Team assignCoach(Long teamId, Long coachId) {
        Team team = findById(teamId);
        assignCoach(team, coachId);
        return team;
    }

    @Transactional
    public Team assignStadium(Long teamId, Long stadiumId) {
        Team team = findById(teamId);
        assignStadium(team, stadiumId);
        return team;
    }

    private void assignCoach(Team team, Long coachId) {
        if (coachId == null) {
            team.setCoach(null);
            return;
        }
        Coach coach = coachRepository.findById(coachId)
                .orElseThrow(() -> new EntityNotFoundException("Coach", coachId));
        teamRepository.findByCoachId(coachId)
                .filter(other -> !other.equals(team))
                .ifPresent(other -> {
                    throw new BusinessValidationException(coach.getFullName() + " already manages "
                            + other.getName() + ". Remove him from that team first.");
                });
        team.setCoach(coach);
    }

    private void assignStadium(Team team, Long stadiumId) {
        if (stadiumId == null) {
            team.setStadium(null);
            return;
        }
        Stadium stadium = stadiumRepository.findById(stadiumId)
                .orElseThrow(() -> new EntityNotFoundException("Stadium", stadiumId));
        teamRepository.findByStadiumId(stadiumId)
                .filter(other -> !other.equals(team))
                .ifPresent(other -> {
                    throw new BusinessValidationException(stadium.getName() + " is already the home of "
                            + other.getName());
                });
        team.setStadium(stadium);
    }
}
