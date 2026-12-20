package com.footballclub.dto;

import com.footballclub.entity.PlayerPosition;
import com.footballclub.entity.PlayerStatistics;
import jakarta.validation.constraints.*;
import java.math.BigDecimal;

/**
 * Form/request object for creating and editing a player (web form and REST API).
 * It contains the statistics of every position; only the ones that match the
 * selected position are used (see FootballPlayer#applyStatistics).
 */
public class PlayerForm {

    private Long id;

    @NotBlank(message = "Full name is required")
    @Size(max = 100, message = "Full name must be at most 100 characters")
    private String fullName;

    @NotNull(message = "Age is required")
    @Min(value = 15, message = "Age must be at least 15")
    @Max(value = 45, message = "Age must be at most 45")
    private Integer age;

    @NotBlank(message = "Nationality is required")
    @Size(max = 60)
    private String nationality;

    @NotNull(message = "Position is required")
    private PlayerPosition position;

    @NotNull(message = "Jersey number is required")
    @Min(value = 1, message = "Jersey number must be between 1 and 99")
    @Max(value = 99, message = "Jersey number must be between 1 and 99")
    private Integer jerseyNumber;

    @NotNull(message = "Market value is required")
    @PositiveOrZero(message = "Market value cannot be negative")
    @Digits(integer = 8, fraction = 2, message = "Market value: at most 2 decimals")
    private BigDecimal marketValue;

    private Long teamId;

    @Size(max = 1000, message = "Biography must be at most 1000 characters")
    private String biography;

    @PositiveOrZero(message = "Goals cannot be negative")
    private Integer goals = 0;

    @PositiveOrZero(message = "Assists cannot be negative")
    private Integer assists = 0;

    @PositiveOrZero(message = "Tackles cannot be negative")
    private Integer tackles = 0;

    @PositiveOrZero(message = "Interceptions cannot be negative")
    private Integer interceptions = 0;

    @PositiveOrZero(message = "Saves cannot be negative")
    private Integer saves = 0;

    @PositiveOrZero(message = "Clean sheets cannot be negative")
    private Integer cleanSheets = 0;

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getFullName() {
        return fullName;
    }

    public void setFullName(String fullName) {
        this.fullName = fullName;
    }

    public Integer getAge() {
        return age;
    }

    public void setAge(Integer age) {
        this.age = age;
    }

    public String getNationality() {
        return nationality;
    }

    public void setNationality(String nationality) {
        this.nationality = nationality;
    }

    public PlayerPosition getPosition() {
        return position;
    }

    public void setPosition(PlayerPosition position) {
        this.position = position;
    }

    public Integer getJerseyNumber() {
        return jerseyNumber;
    }

    public void setJerseyNumber(Integer jerseyNumber) {
        this.jerseyNumber = jerseyNumber;
    }

    public BigDecimal getMarketValue() {
        return marketValue;
    }

    public void setMarketValue(BigDecimal marketValue) {
        this.marketValue = marketValue;
    }

    public Long getTeamId() {
        return teamId;
    }

    public void setTeamId(Long teamId) {
        this.teamId = teamId;
    }

    public String getBiography() {
        return biography;
    }

    public void setBiography(String biography) {
        this.biography = biography;
    }

    public Integer getGoals() {
        return goals;
    }

    public void setGoals(Integer goals) {
        this.goals = goals;
    }

    public Integer getAssists() {
        return assists;
    }

    public void setAssists(Integer assists) {
        this.assists = assists;
    }

    public Integer getTackles() {
        return tackles;
    }

    public void setTackles(Integer tackles) {
        this.tackles = tackles;
    }

    public Integer getInterceptions() {
        return interceptions;
    }

    public void setInterceptions(Integer interceptions) {
        this.interceptions = interceptions;
    }

    public Integer getSaves() {
        return saves;
    }

    public void setSaves(Integer saves) {
        this.saves = saves;
    }

    public Integer getCleanSheets() {
        return cleanSheets;
    }

    public void setCleanSheets(Integer cleanSheets) {
        this.cleanSheets = cleanSheets;
    }

    /** Collects the statistic fields into the value object used by the entities (null -> 0). */
    public PlayerStatistics toStatistics() {
        return new PlayerStatistics(zero(goals), zero(assists), zero(tackles), zero(interceptions),
                zero(saves), zero(cleanSheets));
    }

    private static int zero(Integer value) {
        return value == null ? 0 : value;
    }
}
