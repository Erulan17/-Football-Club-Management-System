package com.footballclub.entity;

import com.footballclub.exception.BusinessValidationException;
import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;

/**
 * COMPOSITION: the score is part of a Match and cannot exist without it.
 * It is an @Embeddable value object - its columns (home_goals, away_goals) live
 * inside the matches table, it has no id and no table of its own.
 */
@Embeddable
public class Score {

    @Column(name = "home_goals")
    private Integer homeGoals;

    @Column(name = "away_goals")
    private Integer awayGoals;

    protected Score() {
    }

    public Score(int homeGoals, int awayGoals) {
        if (homeGoals < 0 || awayGoals < 0) {
            throw new BusinessValidationException("Goals cannot be negative");
        }
        this.homeGoals = homeGoals;
        this.awayGoals = awayGoals;
    }

    /** A score object for a match that has not started yet. */
    public static Score notPlayed() {
        return new Score();
    }

    public boolean isRecorded() {
        return homeGoals != null && awayGoals != null;
    }

    public Integer getHomeGoals() {
        return homeGoals;
    }

    public Integer getAwayGoals() {
        return awayGoals;
    }

    @Override
    public String toString() {
        return isRecorded() ? homeGoals + " - " + awayGoals : "- : -";
    }
}
