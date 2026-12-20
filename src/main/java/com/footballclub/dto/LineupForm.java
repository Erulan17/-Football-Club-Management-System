package com.footballclub.dto;

import jakarta.validation.constraints.*;

/**
 * Adds one player to the line-up of a match.
 */
public class LineupForm {

    @NotNull(message = "Choose a player")
    private Long playerId;

    private boolean starter = true;

    @NotNull(message = "Minutes are required")
    @Min(value = 0, message = "Minutes cannot be negative")
    @Max(value = 130, message = "Minutes must be at most 130")
    private Integer minutesPlayed = 90;

    public Long getPlayerId() {
        return playerId;
    }

    public void setPlayerId(Long playerId) {
        this.playerId = playerId;
    }

    public boolean isStarter() {
        return starter;
    }

    public void setStarter(boolean starter) {
        this.starter = starter;
    }

    public Integer getMinutesPlayed() {
        return minutesPlayed;
    }

    public void setMinutesPlayed(Integer minutesPlayed) {
        this.minutesPlayed = minutesPlayed;
    }
}
