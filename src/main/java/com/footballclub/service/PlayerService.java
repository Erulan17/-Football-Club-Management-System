package com.footballclub.service;

import com.footballclub.dto.PlayerForm;
import com.footballclub.entity.*;
import com.footballclub.exception.BusinessValidationException;
import com.footballclub.exception.DuplicateEntityException;
import com.footballclub.exception.EntityNotFoundException;
import com.footballclub.repository.MatchPlayerRepository;
import com.footballclub.repository.PlayerRepository;
import com.footballclub.repository.RegistrationRepository;
import com.footballclub.repository.TeamRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;

/**
 * Business logic for players: CRUD, search, team assignment, market value and statistics.
 * Controllers call this class; they never talk to repositories directly.
 */
@Service
@Transactional(readOnly = true) // default for all methods; writing methods override it
public class PlayerService {

    public static final int DEFAULT_PAGE_SIZE = 12;

    private final PlayerRepository playerRepository;
    private final TeamRepository teamRepository;
    private final MatchPlayerRepository matchPlayerRepository;
    private final RegistrationRepository registrationRepository;

    // CONSTRUCTOR INJECTION: Spring (the IoC container) creates the repositories and passes
    // them in. Fields are final, so the dependencies can never be missing or replaced.
    public PlayerService(PlayerRepository playerRepository,
                         TeamRepository teamRepository,
                         MatchPlayerRepository matchPlayerRepository,
                         RegistrationRepository registrationRepository) {
        this.playerRepository = playerRepository;
        this.teamRepository = teamRepository;
        this.matchPlayerRepository = matchPlayerRepository;
        this.registrationRepository = registrationRepository;
    }

    // ------------------------------------------------------------------
    // Read
    // ------------------------------------------------------------------

    public List<FootballPlayer> findAll() {
        return playerRepository.findAllByOrderByFullNameAsc();
    }

    public FootballPlayer findById(Long id) {
        return playerRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Player", id));
    }

    /**
     * Search with optional filters, sorting and pagination.
     *
     * @param name     part of the name (null or empty = everyone)
     * @param position position filter (null = all positions)
     * @param teamId   team filter (null = all teams)
     * @param sort     one of: name, valueDesc, valueAsc, ageAsc, jersey
     * @param page     page number, starting from 0
     */
    public Page<FootballPlayer> search(String name, PlayerPosition position, Long teamId,
                                       String sort, int page, int size) {
        Pageable pageable = PageRequest.of(Math.max(page, 0), size, toSort(sort));
        return playerRepository.search(name == null ? "" : name.trim(),
                position == null ? null : position.name(), teamId, pageable);
    }

    /** Overloaded short version: default sort and page size. */
    public Page<FootballPlayer> search(String name, PlayerPosition position, Long teamId) {
        return search(name, position, teamId, "name", 0, DEFAULT_PAGE_SIZE);
    }

    public List<FootballPlayer> findFeatured() {
        return playerRepository.findTop4ByOrderByMarketValueDesc();
    }

    public List<FootballPlayer> findByTeam(Long teamId) {
        return playerRepository.findByTeamIdOrderByJerseyNumberAsc(teamId);
    }

    public List<FootballPlayer> findFreeAgents() {
        return playerRepository.findByTeamIsNullOrderByFullNameAsc();
    }

    public List<MatchPlayer> findAppearances(Long playerId) {
        return matchPlayerRepository.findByPlayerIdOrderByMatchMatchDateDesc(playerId);
    }

    // ------------------------------------------------------------------
    // Create / update / delete
    // ------------------------------------------------------------------

    @Transactional
    public FootballPlayer create(PlayerForm form) {
        Team team = findTeamOrNull(form.getTeamId());
        if (team != null) {
            ensureJerseyIsFree(team, form.getJerseyNumber(), null);
        }
        // The factory decides which subclass (Forward/Defender/Goalkeeper) to build.
        FootballPlayer player = PlayerFactory.create(form.getPosition(), form.getFullName(), form.getAge(),
                form.getNationality(), form.getJerseyNumber(), form.getMarketValue(), form.toStatistics());
        player.setBiography(form.getBiography());
        if (team != null) {
            team.addPlayer(player);
        }
        return playerRepository.save(player);
    }

    @Transactional
    public FootballPlayer update(Long id, PlayerForm form) {
        FootballPlayer player = findById(id);
        if (form.getPosition() != null && form.getPosition() != player.getPosition()) {
            throw new BusinessValidationException(
                    "The position of an existing player cannot be changed. Create a new player instead.");
        }
        Team newTeam = findTeamOrNull(form.getTeamId());
        if (newTeam != null) {
            ensureJerseyIsFree(newTeam, form.getJerseyNumber(), player.getId());
        }
        player.setFullName(form.getFullName());
        player.setAge(form.getAge());
        player.setNationality(form.getNationality());
        player.setJerseyNumber(form.getJerseyNumber());
        player.updateMarketValue(form.getMarketValue());
        player.setBiography(form.getBiography());
        player.applyStatistics(form.toStatistics()); // polymorphic call
        moveToTeam(player, newTeam);
        return player; // managed entity: changes are saved automatically at commit (dirty checking)
    }

    @Transactional
    public FootballPlayer updateMarketValue(Long id, BigDecimal newValue) {
        FootballPlayer player = findById(id);
        player.updateMarketValue(newValue);
        return player;
    }

    @Transactional
    public FootballPlayer updateStatistics(Long id, PlayerStatistics statistics) {
        FootballPlayer player = findById(id);
        player.applyStatistics(statistics);
        return player;
    }

    /**
     * Assigns a player to a team without a transfer fee (or releases him when teamId is null).
     * Paid moves between clubs go through TransferService instead.
     */
    @Transactional
    public FootballPlayer assignToTeam(Long playerId, Long teamId) {
        FootballPlayer player = findById(playerId);
        Team team = findTeamOrNull(teamId);
        if (team != null) {
            ensureJerseyIsFree(team, player.getJerseyNumber(), player.getId());
        }
        moveToTeam(player, team);
        return player;
    }

    @Transactional
    public void delete(Long id) {
        FootballPlayer player = findById(id);
        // keep approved registration requests as history, but drop the link to the deleted player
        registrationRepository.findByCreatedPlayerId(id).forEach(RegistrationRequest::forgetCreatedPlayer);
        if (player.getTeam() != null) {
            player.getTeam().removePlayer(player);
        }
        playerRepository.delete(player); // transfers and appearances are removed by cascade
    }

    // ------------------------------------------------------------------
    // Helpers
    // ------------------------------------------------------------------

    private void moveToTeam(FootballPlayer player, Team newTeam) {
        Team current = player.getTeam();
        if (newTeam == null) {
            if (current != null) {
                current.removePlayer(player);
            }
        } else if (!newTeam.equals(current)) {
            newTeam.addPlayer(player);
        }
    }

    private Team findTeamOrNull(Long teamId) {
        if (teamId == null) {
            return null;
        }
        return teamRepository.findById(teamId).orElseThrow(() -> new EntityNotFoundException("Team", teamId));
    }

    private void ensureJerseyIsFree(Team team, int jerseyNumber, Long playerId) {
        boolean taken = playerId == null
                ? playerRepository.existsByTeamIdAndJerseyNumber(team.getId(), jerseyNumber)
                : playerRepository.existsByTeamIdAndJerseyNumberAndIdNot(team.getId(), jerseyNumber, playerId);
        if (taken) {
            throw new DuplicateEntityException("Jersey number " + jerseyNumber + " is already taken at " + team.getName());
        }
    }

    private Sort toSort(String sort) {
        if (sort == null) {
            return Sort.by("fullName");
        }
        return switch (sort) {
            case "valueDesc" -> Sort.by(Sort.Direction.DESC, "marketValue").and(Sort.by("fullName"));
            case "valueAsc" -> Sort.by(Sort.Direction.ASC, "marketValue").and(Sort.by("fullName"));
            case "ageAsc" -> Sort.by("age").and(Sort.by("fullName"));
            case "jersey" -> Sort.by("jerseyNumber");
            default -> Sort.by("fullName");
        };
    }
}
