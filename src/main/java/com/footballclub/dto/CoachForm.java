package com.footballclub.dto;

import jakarta.validation.constraints.*;

/**
 * Form/request object for creating and editing a coach.
 * teamId optionally assigns the coach to a team in the same step.
 */
public class CoachForm {

    private Long id;

    @NotBlank(message = "Full name is required")
    @Size(max = 100)
    private String fullName;

    @NotBlank(message = "Nationality is required")
    @Size(max = 60)
    private String nationality;

    @NotNull(message = "Experience is required")
    @Min(value = 0, message = "Experience cannot be negative")
    @Max(value = 60, message = "Experience must be at most 60 years")
    private Integer experienceYears;

    @Pattern(regexp = "^$|^\\d(-\\d){2,3}$", message = "Formation must look like 4-3-3 or 4-2-3-1")
    private String preferredFormation;

    private Long teamId;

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

    public String getNationality() {
        return nationality;
    }

    public void setNationality(String nationality) {
        this.nationality = nationality;
    }

    public Integer getExperienceYears() {
        return experienceYears;
    }

    public void setExperienceYears(Integer experienceYears) {
        this.experienceYears = experienceYears;
    }

    public String getPreferredFormation() {
        return preferredFormation;
    }

    public void setPreferredFormation(String preferredFormation) {
        this.preferredFormation = preferredFormation;
    }

    public Long getTeamId() {
        return teamId;
    }

    public void setTeamId(Long teamId) {
        this.teamId = teamId;
    }
}
