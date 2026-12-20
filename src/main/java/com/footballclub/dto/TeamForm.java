package com.footballclub.dto;

import jakarta.validation.constraints.*;
import java.math.BigDecimal;

/**
 * Form/request object for creating and editing a team.
 */
public class TeamForm {

    private Long id;

    @NotBlank(message = "Team name is required")
    @Size(max = 100)
    private String name;

    @NotBlank(message = "Short name is required")
    @Size(max = 5, message = "Short name must be at most 5 characters")
    private String shortName;

    @NotBlank(message = "Country is required")
    @Size(max = 60)
    private String country;

    @Min(value = 1850, message = "Founded year must be after 1850")
    @Max(value = 2100, message = "Founded year is not valid")
    private Integer foundedYear;

    @NotNull(message = "Budget is required")
    @PositiveOrZero(message = "Budget cannot be negative")
    @Digits(integer = 10, fraction = 2)
    private BigDecimal budget;

    @Pattern(regexp = "^#[0-9a-fA-F]{6}$", message = "Colour must look like #1A2B3C")
    private String primaryColor = "#198754";

    private Long coachId;

    private Long stadiumId;

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getShortName() {
        return shortName;
    }

    public void setShortName(String shortName) {
        this.shortName = shortName;
    }

    public String getCountry() {
        return country;
    }

    public void setCountry(String country) {
        this.country = country;
    }

    public Integer getFoundedYear() {
        return foundedYear;
    }

    public void setFoundedYear(Integer foundedYear) {
        this.foundedYear = foundedYear;
    }

    public BigDecimal getBudget() {
        return budget;
    }

    public void setBudget(BigDecimal budget) {
        this.budget = budget;
    }

    public String getPrimaryColor() {
        return primaryColor;
    }

    public void setPrimaryColor(String primaryColor) {
        this.primaryColor = primaryColor;
    }

    public Long getCoachId() {
        return coachId;
    }

    public void setCoachId(Long coachId) {
        this.coachId = coachId;
    }

    public Long getStadiumId() {
        return stadiumId;
    }

    public void setStadiumId(Long stadiumId) {
        this.stadiumId = stadiumId;
    }
}
