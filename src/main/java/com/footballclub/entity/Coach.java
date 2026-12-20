package com.footballclub.entity;

import com.footballclub.exception.BusinessValidationException;
import jakarta.persistence.*;

/** A head coach. A coach manages at most one team and a team has at most one coach (1:1). */
@Entity
@Table(name = "coaches")
public class Coach {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "full_name", nullable = false, length = 100)
    private String fullName;

    @Column(name = "nationality", nullable = false, length = 60)
    private String nationality;

    @Column(name = "experience_years", nullable = false)
    private int experienceYears;

    @Column(name = "preferred_formation", length = 10)
    private String preferredFormation;

    /** Inverse side of Team.coach (the foreign key coach_id is in the teams table). */
    @OneToOne(mappedBy = "coach")
    private Team team;

    protected Coach() {
    }

    public Coach(String fullName, String nationality, int experienceYears, String preferredFormation) {
        update(fullName, nationality, experienceYears, preferredFormation);
    }

    public void update(String fullName, String nationality, int experienceYears, String preferredFormation) {
        if (fullName == null || fullName.isBlank()) {
            throw new BusinessValidationException("Coach name cannot be empty");
        }
        if (nationality == null || nationality.isBlank()) {
            throw new BusinessValidationException("Nationality cannot be empty");
        }
        if (experienceYears < 0 || experienceYears > 60) {
            throw new BusinessValidationException("Experience must be between 0 and 60 years");
        }
        this.fullName = fullName.trim();
        this.nationality = nationality.trim();
        this.experienceYears = experienceYears;
        this.preferredFormation = (preferredFormation == null || preferredFormation.isBlank())
                ? null : preferredFormation.trim();
    }

    public boolean isAssigned() {
        return team != null;
    }

    public Long getId() {
        return id;
    }

    public String getFullName() {
        return fullName;
    }

    public String getNationality() {
        return nationality;
    }

    public int getExperienceYears() {
        return experienceYears;
    }

    public String getPreferredFormation() {
        return preferredFormation;
    }

    public Team getTeam() {
        return team;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Coach other)) return false;
        return id != null && id.equals(other.getId());
    }

    @Override
    public int hashCode() {
        return Coach.class.hashCode();
    }

    @Override
    public String toString() {
        return "Coach{id=" + id + ", name='" + fullName + "', experience=" + experienceYears + "y}";
    }
}
