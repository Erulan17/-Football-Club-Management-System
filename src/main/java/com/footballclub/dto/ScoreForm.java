package com.footballclub.dto;

import com.footballclub.entity.MatchStatus;
import jakarta.validation.constraints.*;

/**
 * Small form used to update only the score and the status of a match.
 */
public class ScoreForm {

    @NotNull(message = "Home goals are required")
    @Min(value = 0, message = "Goals cannot be negative")
    @Max(50)
    private Integer homeGoals;

    @NotNull(message = "Away goals are required")
    @Min(value = 0, message = "Goals cannot be negative")
    @Max(50)
    private Integer awayGoals;

    @NotNull
    private MatchStatus status = MatchStatus.FINISHED;

    public Integer getHomeGoals() {
        return homeGoals;
    }

    public void setHomeGoals(Integer homeGoals) {
        this.homeGoals = homeGoals;
    }

    public Integer getAwayGoals() {
        return awayGoals;
    }

    public void setAwayGoals(Integer awayGoals) {
        this.awayGoals = awayGoals;
    }

    public MatchStatus getStatus() {
        return status;
    }

    public void setStatus(MatchStatus status) {
        this.status = status;
    }
}
