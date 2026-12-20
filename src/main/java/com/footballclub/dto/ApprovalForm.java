package com.footballclub.dto;

import jakarta.validation.constraints.*;
import java.math.BigDecimal;

/**
 * Data the admin enters when approving a registration request:
 * the new player's club (optional), shirt number and starting market value.
 */
public class ApprovalForm {

    private Long teamId;

    @NotNull(message = "Jersey number is required")
    @Min(value = 1, message = "Jersey number must be between 1 and 99")
    @Max(value = 99, message = "Jersey number must be between 1 and 99")
    private Integer jerseyNumber;

    @NotNull(message = "Market value is required")
    @PositiveOrZero(message = "Market value cannot be negative")
    private BigDecimal marketValue = new BigDecimal("0.50");

    @NotBlank(message = "Nationality is required")
    @Size(max = 60)
    private String nationality = "Unknown";

    @Size(max = 255)
    private String note;

    public Long getTeamId() {
        return teamId;
    }

    public void setTeamId(Long teamId) {
        this.teamId = teamId;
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

    public String getNationality() {
        return nationality;
    }

    public void setNationality(String nationality) {
        this.nationality = nationality;
    }

    public String getNote() {
        return note;
    }

    public void setNote(String note) {
        this.note = note;
    }
}
