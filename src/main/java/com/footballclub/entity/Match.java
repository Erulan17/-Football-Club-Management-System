package com.footballclub.entity;

import com.footballclub.exception.BusinessValidationException;
import com.footballclub.exception.DuplicateEntityException;
import jakarta.persistence.*;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * A match between a home team and an away team.
 * The line-up (which players took part) is the N:M relationship between matches and
 * players, modelled with the explicit {@link MatchPlayer} entity.
 */
@Entity
@Table(name = "matches")
public class Match {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "home_team_id", nullable = false)
    private Team homeTeam;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "away_team_id", nullable = false)
    private Team awayTeam;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "stadium_id")
    private Stadium stadium;

    @Column(name = "match_date", nullable = false)
    private LocalDateTime matchDate;

    @Column(name = "competition", nullable = false, length = 60)
    private String competition;

    @Enumerated(EnumType.STRING)
    @JdbcTypeCode(SqlTypes.VARCHAR) // stored as VARCHAR (matches schema.sql), not a native ENUM type
    @Column(name = "status", nullable = false, length = 20)
    private MatchStatus status = MatchStatus.SCHEDULED;

    @Embedded
    private Score score;

    // COMPOSITION: line-up rows belong to the match. Saving the match saves them,
    // removing a row from the list deletes it (orphanRemoval).
    @OneToMany(mappedBy = "match", cascade = CascadeType.ALL, orphanRemoval = true)
    @OrderBy("starter DESC, id ASC")
    private List<MatchPlayer> lineup = new ArrayList<>();

    protected Match() {
    }

    public Match(Team homeTeam, Team awayTeam, Stadium stadium, LocalDateTime matchDate, String competition) {
        schedule(homeTeam, awayTeam, stadium, matchDate, competition);
    }

    /** Sets teams, place and time. Business rule: a team cannot play against itself. */
    public void schedule(Team homeTeam, Team awayTeam, Stadium stadium, LocalDateTime matchDate, String competition) {
        if (homeTeam == null || awayTeam == null) {
            throw new BusinessValidationException("Both home and away team are required");
        }
        if (homeTeam.equals(awayTeam)) {
            throw new BusinessValidationException("A team cannot play against itself");
        }
        if (matchDate == null) {
            throw new BusinessValidationException("Match date is required");
        }
        if (competition == null || competition.isBlank()) {
            throw new BusinessValidationException("Competition is required");
        }
        this.homeTeam = homeTeam;
        this.awayTeam = awayTeam;
        this.stadium = stadium;
        this.matchDate = matchDate;
        this.competition = competition.trim();
    }

    /**
     * Changes the status and the score together, keeping them consistent:
     * <ul>
     *   <li>FINISHED needs a score;</li>
     *   <li>LIVE without a score starts at 0 - 0;</li>
     *   <li>SCHEDULED, POSTPONED and CANCELLED matches have no score.</li>
     * </ul>
     */
    public void updateStatus(MatchStatus newStatus, Integer homeGoals, Integer awayGoals) {
        if (newStatus == null) {
            throw new BusinessValidationException("Match status is required");
        }
        if (newStatus.allowsScore()) {
            boolean scoreGiven = homeGoals != null && awayGoals != null;
            if (!scoreGiven && newStatus == MatchStatus.FINISHED) {
                throw new BusinessValidationException("Enter the score before marking the match as finished");
            }
            this.score = scoreGiven ? new Score(homeGoals, awayGoals) : new Score(0, 0);
        } else {
            this.score = null;
        }
        this.status = newStatus;
    }

    /** Stores the final result and marks the match as finished. */
    public void recordResult(int homeGoals, int awayGoals) {
        updateStatus(MatchStatus.FINISHED, homeGoals, awayGoals);
    }

    // ------------------------------------------------------------------
    // Line-up (N:M with players)
    // ------------------------------------------------------------------

    public MatchPlayer addToLineup(FootballPlayer player, boolean starter, int minutesPlayed) {
        Team team = player.getTeam();
        if (team == null || !(team.equals(homeTeam) || team.equals(awayTeam))) {
            throw new BusinessValidationException(
                    player.getFullName() + " does not play for " + homeTeam.getName() + " or " + awayTeam.getName());
        }
        boolean alreadyIn = lineup.stream().anyMatch(mp -> mp.getPlayer().equals(player));
        if (alreadyIn) {
            throw new DuplicateEntityException(player.getFullName() + " is already in the line-up");
        }
        MatchPlayer entry = new MatchPlayer(this, player, starter, minutesPlayed);
        lineup.add(entry);
        return entry;
    }

    public void removeFromLineup(Long matchPlayerId) {
        lineup.removeIf(mp -> mp.getId() != null && mp.getId().equals(matchPlayerId));
    }

    public List<MatchPlayer> getLineupOf(Team team) {
        return lineup.stream().filter(mp -> team.equals(mp.getTeamAtMatch())).toList();
    }

    // ------------------------------------------------------------------
    // Derived information
    // ------------------------------------------------------------------

    public boolean isUpcoming() {
        return status == MatchStatus.SCHEDULED || status == MatchStatus.POSTPONED;
    }

    public boolean involves(Team team) {
        return team.equals(homeTeam) || team.equals(awayTeam);
    }

    /** The winner, or null for a draw or a match without a result. */
    public Team getWinner() {
        Score s = getScore();
        if (status != MatchStatus.FINISHED || !s.isRecorded() || s.getHomeGoals().equals(s.getAwayGoals())) {
            return null;
        }
        return s.getHomeGoals() > s.getAwayGoals() ? homeTeam : awayTeam;
    }

    /** "2 - 1" for played matches, "vs" otherwise. */
    public String getResultLabel() {
        return getScore().isRecorded() ? getScore().toString() : "vs";
    }

    /** Stadium of the match, or the home team's stadium when none was given. */
    public Stadium getVenue() {
        return stadium != null ? stadium : homeTeam.getStadium();
    }

    // ------------------------------------------------------------------
    // Getters
    // ------------------------------------------------------------------

    public Long getId() {
        return id;
    }

    public Team getHomeTeam() {
        return homeTeam;
    }

    public Team getAwayTeam() {
        return awayTeam;
    }

    public Stadium getStadium() {
        return stadium;
    }

    public LocalDateTime getMatchDate() {
        return matchDate;
    }

    public String getCompetition() {
        return competition;
    }

    public MatchStatus getStatus() {
        return status;
    }

    /** Never null: Hibernate sets an embedded object to null when all its columns are NULL. */
    public Score getScore() {
        return score != null ? score : Score.notPlayed();
    }

    public List<MatchPlayer> getLineup() {
        return Collections.unmodifiableList(lineup);
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Match other)) return false;
        return id != null && id.equals(other.getId());
    }

    @Override
    public int hashCode() {
        return Match.class.hashCode();
    }

    @Override
    public String toString() {
        return "Match{id=" + id + ", " + (homeTeam != null ? homeTeam.getName() : "?") + " "
                + getResultLabel() + " " + (awayTeam != null ? awayTeam.getName() : "?")
                + ", date=" + matchDate + ", status=" + status + "}";
    }
}
