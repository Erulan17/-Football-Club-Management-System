package com.footballclub.entity;

import com.footballclub.exception.BusinessValidationException;
import com.footballclub.exception.InsufficientBudgetException;
import jakarta.persistence.*;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * A football team.
 * <ul>
 *   <li>1:N players (a team HAS players; association - players live on without the team)</li>
 *   <li>1:1 coach and 1:1 stadium (unique foreign keys coach_id and stadium_id)</li>
 *   <li>1:N home matches and 1:N away matches</li>
 * </ul>
 * The budget can only change through {@link #spend} and {@link #earn}, which protect it
 * from going negative (encapsulation of a business rule inside the entity).
 */
@Entity
@Table(name = "teams")
public class Team {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "name", nullable = false, unique = true, length = 100)
    private String name;

    @Column(name = "short_name", nullable = false, length = 5)
    private String shortName;

    @Column(name = "country", nullable = false, length = 60)
    private String country;

    @Column(name = "founded_year")
    private Integer foundedYear;

    /** Transfer budget in millions of euros. */
    @Column(name = "budget", nullable = false, precision = 12, scale = 2)
    private BigDecimal budget;

    /** Club colour (#RRGGBB) used for the logo placeholder. */
    @Column(name = "primary_color", nullable = false, length = 7)
    private String primaryColor;

    @OneToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "coach_id", unique = true)
    private Coach coach;

    @OneToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "stadium_id", unique = true)
    private Stadium stadium;

    @OneToMany(mappedBy = "team")
    @OrderBy("jerseyNumber ASC")
    private List<FootballPlayer> players = new ArrayList<>();

    @OneToMany(mappedBy = "homeTeam")
    @OrderBy("matchDate DESC")
    private List<Match> homeMatches = new ArrayList<>();

    @OneToMany(mappedBy = "awayTeam")
    @OrderBy("matchDate DESC")
    private List<Match> awayMatches = new ArrayList<>();

    protected Team() {
    }

    public Team(String name, String shortName, String country, Integer foundedYear,
                BigDecimal budget, String primaryColor) {
        update(name, shortName, country, foundedYear, budget, primaryColor);
    }

    /** Updates all simple fields at once, with validation. */
    public void update(String name, String shortName, String country, Integer foundedYear,
                       BigDecimal budget, String primaryColor) {
        if (name == null || name.isBlank()) {
            throw new BusinessValidationException("Team name cannot be empty");
        }
        if (shortName == null || shortName.isBlank() || shortName.trim().length() > 5) {
            throw new BusinessValidationException("Short name must have 1 to 5 characters");
        }
        if (country == null || country.isBlank()) {
            throw new BusinessValidationException("Country cannot be empty");
        }
        if (budget == null || budget.signum() < 0) {
            throw new BusinessValidationException("Budget cannot be negative");
        }
        this.name = name.trim();
        this.shortName = shortName.trim().toUpperCase();
        this.country = country.trim();
        this.foundedYear = foundedYear;
        this.budget = budget;
        this.primaryColor = (primaryColor == null || !primaryColor.matches("#[0-9a-fA-F]{6}"))
                ? "#198754" : primaryColor;
    }

    // ------------------------------------------------------------------
    // Squad management (keeps both sides of the relationship in sync)
    // ------------------------------------------------------------------

    public void addPlayer(FootballPlayer player) {
        Team previous = player.getTeam();
        if (previous != null) {
            // call a method (not the field) because "previous" may be a lazy Hibernate proxy
            previous.removePlayer(player);
        }
        players.add(player);
        player.setTeam(this);
    }

    public void removePlayer(FootballPlayer player) {
        players.remove(player);
        player.setTeam(null);
    }

    public boolean hasJerseyNumber(int jerseyNumber, Long ignoredPlayerId) {
        return players.stream().anyMatch(p -> p.getJerseyNumber() == jerseyNumber
                && (ignoredPlayerId == null || !ignoredPlayerId.equals(p.getId())));
    }

    // ------------------------------------------------------------------
    // Budget (business logic inside the entity)
    // ------------------------------------------------------------------

    public boolean canAfford(BigDecimal amount) {
        return budget.compareTo(amount) >= 0;
    }

    /** Pays money out of the budget. Throws if the team cannot afford it. */
    public void spend(BigDecimal amount) {
        if (amount.signum() < 0) {
            throw new BusinessValidationException("Amount cannot be negative");
        }
        if (!canAfford(amount)) {
            throw new InsufficientBudgetException(name, budget, amount);
        }
        budget = budget.subtract(amount);
    }

    /** Receives money into the budget. */
    public void earn(BigDecimal amount) {
        if (amount.signum() < 0) {
            throw new BusinessValidationException("Amount cannot be negative");
        }
        budget = budget.add(amount);
    }

    /** Sum of all players' market values. */
    public BigDecimal getSquadValue() {
        return players.stream().map(FootballPlayer::getMarketValue).reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    public int getSquadSize() {
        return players.size();
    }

    /** All matches of the team, newest first. */
    public List<Match> getAllMatches() {
        List<Match> all = new ArrayList<>(homeMatches);
        all.addAll(awayMatches);
        all.sort((a, b) -> b.getMatchDate().compareTo(a.getMatchDate()));
        return all;
    }

    // ------------------------------------------------------------------
    // Getters / setters
    // ------------------------------------------------------------------

    public Long getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public String getShortName() {
        return shortName;
    }

    public String getCountry() {
        return country;
    }

    public Integer getFoundedYear() {
        return foundedYear;
    }

    public BigDecimal getBudget() {
        return budget;
    }

    public String getPrimaryColor() {
        return primaryColor;
    }

    public Coach getCoach() {
        return coach;
    }

    public void setCoach(Coach coach) {
        this.coach = coach;
    }

    public Stadium getStadium() {
        return stadium;
    }

    public void setStadium(Stadium stadium) {
        this.stadium = stadium;
    }

    public List<FootballPlayer> getPlayers() {
        return Collections.unmodifiableList(players);
    }

    public List<Match> getHomeMatches() {
        return Collections.unmodifiableList(homeMatches);
    }

    public List<Match> getAwayMatches() {
        return Collections.unmodifiableList(awayMatches);
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Team other)) return false;
        return id != null && id.equals(other.getId());
    }

    @Override
    public int hashCode() {
        return Team.class.hashCode();
    }

    @Override
    public String toString() {
        return "Team{id=" + id + ", name='" + name + "', country='" + country + "', budget=" + budget + "}";
    }
}
