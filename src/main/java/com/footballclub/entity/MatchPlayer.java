package com.footballclub.entity;

import com.footballclub.exception.BusinessValidationException;
import jakarta.persistence.*;

/**
 * Explicit join entity for the N:M relationship Match <-> FootballPlayer.
 * It is a real entity (not just @ManyToMany) because the relationship has its own data:
 * whether the player started and how many minutes he played.
 */
@Entity
@Table(name = "match_players",
        uniqueConstraints = @UniqueConstraint(name = "uk_match_players_match_player",
                columnNames = {"match_id", "player_id"}))
public class MatchPlayer {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "match_id", nullable = false)
    private Match match;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "player_id", nullable = false)
    private FootballPlayer player;

    /** Team the player represented in this match (he may have been transferred since). */
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "team_id", nullable = false)
    private Team teamAtMatch;

    @Column(name = "starter", nullable = false)
    private boolean starter;

    @Column(name = "minutes_played", nullable = false)
    private int minutesPlayed;

    protected MatchPlayer() {
    }

    MatchPlayer(Match match, FootballPlayer player, boolean starter, int minutesPlayed) {
        if (minutesPlayed < 0 || minutesPlayed > 130) {
            throw new BusinessValidationException("Minutes played must be between 0 and 130");
        }
        this.match = match;
        this.player = player;
        this.teamAtMatch = player.getTeam();
        this.starter = starter;
        this.minutesPlayed = minutesPlayed;
    }

    public Long getId() {
        return id;
    }

    public Match getMatch() {
        return match;
    }

    public FootballPlayer getPlayer() {
        return player;
    }

    public Team getTeamAtMatch() {
        return teamAtMatch;
    }

    public boolean isStarter() {
        return starter;
    }

    public int getMinutesPlayed() {
        return minutesPlayed;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof MatchPlayer other)) return false;
        return id != null && id.equals(other.getId());
    }

    @Override
    public int hashCode() {
        return MatchPlayer.class.hashCode();
    }

    @Override
    public String toString() {
        return "MatchPlayer{id=" + id + ", starter=" + starter + ", minutes=" + minutesPlayed + "}";
    }
}
