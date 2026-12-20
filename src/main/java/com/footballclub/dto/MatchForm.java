package com.footballclub.dto;

import com.footballclub.entity.MatchStatus;
import com.footballclub.validation.DifferentTeams;
import com.footballclub.validation.HasTeams;
import jakarta.validation.constraints.*;
import java.time.LocalDateTime;
import org.springframework.format.annotation.DateTimeFormat;

/**
 * Form/request object for creating and editing a match.
 * {@link DifferentTeams} is our own class-level validation annotation.
 */
@DifferentTeams
public class MatchForm implements HasTeams {

    private Long id;

    @NotNull(message = "Home team is required")
    private Long homeTeamId;

    @NotNull(message = "Away team is required")
    private Long awayTeamId;

    private Long stadiumId;

    @NotNull(message = "Match date is required")
    @DateTimeFormat(pattern = "yyyy-MM-dd'T'HH:mm")
    private LocalDateTime matchDate;

    @NotBlank(message = "Competition is required")
    @Size(max = 60)
    private String competition = "Friendly";

    @NotNull(message = "Status is required")
    private MatchStatus status = MatchStatus.SCHEDULED;

    @Min(value = 0, message = "Goals cannot be negative")
    @Max(value = 50, message = "That is a lot of goals")
    private Integer homeGoals;

    @Min(value = 0, message = "Goals cannot be negative")
    @Max(value = 50, message = "That is a lot of goals")
    private Integer awayGoals;

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    @Override
    public Long getHomeTeamId() {
        return homeTeamId;
    }

    public void setHomeTeamId(Long homeTeamId) {
        this.homeTeamId = homeTeamId;
    }

    @Override
    public Long getAwayTeamId() {
        return awayTeamId;
    }

    public void setAwayTeamId(Long awayTeamId) {
        this.awayTeamId = awayTeamId;
    }

    public Long getStadiumId() {
        return stadiumId;
    }

    public void setStadiumId(Long stadiumId) {
        this.stadiumId = stadiumId;
    }

    public LocalDateTime getMatchDate() {
        return matchDate;
    }

    public void setMatchDate(LocalDateTime matchDate) {
        this.matchDate = matchDate;
    }

    public String getCompetition() {
        return competition;
    }

    public void setCompetition(String competition) {
        this.competition = competition;
    }

    public MatchStatus getStatus() {
        return status;
    }

    public void setStatus(MatchStatus status) {
        this.status = status;
    }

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
}
