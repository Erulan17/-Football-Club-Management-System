package com.footballclub.service;

import com.footballclub.dto.ActivityItem;
import com.footballclub.dto.DashboardStats;
import com.footballclub.dto.StandingRow;
import com.footballclub.dto.TopPlayer;
import com.footballclub.entity.*;
import com.footballclub.repository.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.*;

/**
 * Read-only statistics for the dashboard and the public pages.
 * This class shows the Java Collections API at work (List, Map, TreeMap, LinkedHashMap,
 * Comparator) and uses the player interfaces Scorer and Defending polymorphically.
 */
@Service
@Transactional(readOnly = true)
public class StatisticsService {

    private final PlayerRepository playerRepository;
    private final TeamRepository teamRepository;
    private final MatchRepository matchRepository;
    private final TransferRepository transferRepository;
    private final RegistrationRepository registrationRepository;
    private final CoachRepository coachRepository;

    public StatisticsService(PlayerRepository playerRepository, TeamRepository teamRepository,
                             MatchRepository matchRepository, TransferRepository transferRepository,
                             RegistrationRepository registrationRepository, CoachRepository coachRepository) {
        this.playerRepository = playerRepository;
        this.teamRepository = teamRepository;
        this.matchRepository = matchRepository;
        this.transferRepository = transferRepository;
        this.registrationRepository = registrationRepository;
        this.coachRepository = coachRepository;
    }

    public DashboardStats getDashboardStats() {
        long finished = matchRepository.countByStatus(MatchStatus.FINISHED);
        long upcoming = matchRepository.countByStatus(MatchStatus.SCHEDULED)
                + matchRepository.countByStatus(MatchStatus.POSTPONED)
                + matchRepository.countByStatus(MatchStatus.LIVE);
        return new DashboardStats(
                playerRepository.count(),
                teamRepository.count(),
                matchRepository.count(),
                upcoming,
                finished,
                registrationRepository.countByStatus(RegistrationStatus.PENDING),
                transferRepository.count(),
                coachRepository.count(),
                playerRepository.sumMarketValue(),
                transferRepository.sumFees());
    }

    /** Players that implement Scorer, ordered by goals then assists. */
    public List<TopPlayer> getTopScorers(int limit) {
        return playerRepository.findAll().stream()
                .filter(p -> p instanceof Scorer)
                .sorted(Comparator.comparingInt((FootballPlayer p) -> ((Scorer) p).getGoals())
                        .thenComparingInt(p -> ((Scorer) p).getAssists())
                        .reversed())
                .limit(limit)
                .map(p -> toTopPlayer(p, ((Scorer) p).getGoals()))
                .toList();
    }

    /** Players that implement Defending (defenders AND goalkeepers), by defense score. */
    public List<TopPlayer> getBestDefenders(int limit) {
        return playerRepository.findAll().stream()
                .filter(p -> p instanceof Defending)
                .sorted(Comparator.comparingInt((FootballPlayer p) -> ((Defending) p).calculateDefenseScore()).reversed())
                .limit(limit)
                .map(p -> toTopPlayer(p, ((Defending) p).calculateDefenseScore()))
                .toList();
    }

    /**
     * POLYMORPHISM in action: one call, calculatePerformanceScore(), and each object
     * runs the formula of its own class (Forward, Defender or Goalkeeper).
     */
    public List<TopPlayer> getTopPerformers(int limit) {
        return playerRepository.findAll().stream()
                .sorted(PlayerComparators.BY_PERFORMANCE_DESC)
                .limit(limit)
                .map(p -> toTopPlayer(p, p.calculatePerformanceScore()))
                .toList();
    }

    /** Average age per position (from the original console project), sorted by position name. */
    public Map<String, Double> getAverageAgeByPosition() {
        Map<String, List<Integer>> agesByPosition = new TreeMap<>();
        for (FootballPlayer p : playerRepository.findAll()) {
            agesByPosition.computeIfAbsent(p.getPosition().getDisplayName(), k -> new ArrayList<>()).add(p.getAge());
        }
        Map<String, Double> result = new TreeMap<>();
        agesByPosition.forEach((position, ages) ->
                result.put(position, ages.stream().mapToInt(Integer::intValue).average().orElse(0)));
        return result;
    }

    /** Number of players per position, e.g. {Defender=7, Forward=8, Goalkeeper=5}. */
    public Map<String, Long> getPlayerCountByPosition() {
        Map<String, Long> result = new TreeMap<>();
        for (FootballPlayer p : playerRepository.findAll()) {
            result.merge(p.getPosition().getDisplayName(), 1L, Long::sum);
        }
        return result;
    }

    /** League table built from all finished matches: points, then goal difference, then goals scored. */
    public List<StandingRow> getStandings() {
        Map<Long, StandingRow> table = new LinkedHashMap<>();
        for (Team team : teamRepository.findAllByOrderByNameAsc()) {
            table.put(team.getId(), new StandingRow(team.getId(), team.getName(), team.getShortName(),
                    team.getPrimaryColor()));
        }
        for (Match m : matchRepository.findByStatusOrderByMatchDateDesc(MatchStatus.FINISHED)) {
            Score s = m.getScore();
            if (!s.isRecorded()) {
                continue;
            }
            table.get(m.getHomeTeam().getId()).addResult(s.getHomeGoals(), s.getAwayGoals());
            table.get(m.getAwayTeam().getId()).addResult(s.getAwayGoals(), s.getHomeGoals());
        }
        List<StandingRow> rows = new ArrayList<>(table.values());
        rows.sort(Comparator.comparingInt(StandingRow::getPoints)
                .thenComparingInt(StandingRow::getGoalDifference)
                .thenComparingInt(StandingRow::getGoalsFor)
                .reversed());
        return rows;
    }

    /** Combined, newest-first feed of transfers, registration requests and results. */
    public List<ActivityItem> getRecentActivities(int limit) {
        List<ActivityItem> items = new ArrayList<>();
        for (Transfer t : transferRepository.findTop5ByOrderByTransferDateDescIdDesc()) {
            items.add(new ActivityItem(t.getTransferDate().atStartOfDay(), "bi-arrow-left-right",
                    "Transfer: " + t.getPlayer().getFullName(),
                    (t.getFromTeam() != null ? t.getFromTeam().getName() : "Free agent") + " → "
                            + t.getToTeam().getName() + " for " + t.getFee().stripTrailingZeros().toPlainString()
                            + " M EUR",
                    "/admin/transfers"));
        }
        for (RegistrationRequest r : registrationRepository.findTop5ByOrderByCreatedAtDesc()) {
            items.add(new ActivityItem(r.getCreatedAt(), "bi-person-plus",
                    "Registration request: " + r.getFullName(),
                    r.getPosition().getDisplayName() + ", age " + r.getAge() + " - " + r.getStatus().getDisplayName(),
                    "/admin/registrations"));
        }
        matchRepository.findByStatusOrderByMatchDateDesc(MatchStatus.FINISHED).stream().limit(5).forEach(m ->
                items.add(new ActivityItem(m.getMatchDate(), "bi-trophy",
                        "Result: " + m.getHomeTeam().getName() + " " + m.getResultLabel() + " " + m.getAwayTeam().getName(),
                        m.getCompetition(), "/admin/matches/" + m.getId() + "/edit")));
        items.sort(Comparator.comparing(ActivityItem::time).reversed());
        return items.stream().limit(limit).toList();
    }

    public BigDecimal getTotalMarketValue() {
        return playerRepository.sumMarketValue();
    }

    private TopPlayer toTopPlayer(FootballPlayer p, double value) {
        return new TopPlayer(p.getId(), p.getFullName(), p.getTeam() != null ? p.getTeam().getName() : "Free agent",
                p.getPosition().getDisplayName(), value);
    }
}
