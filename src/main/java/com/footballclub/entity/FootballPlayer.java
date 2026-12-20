package com.footballclub.entity;

import com.footballclub.exception.BusinessValidationException;
import jakarta.persistence.*;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Map;

/**
 * ABSTRACTION + INHERITANCE root of the player hierarchy.
 *
 * <p>A FootballPlayer object can never be created directly (the class is abstract);
 * only {@link Forward}, {@link Defender} and {@link Goalkeeper} exist. Everything they
 * share (name, age, jersey, value, team) lives here; everything that depends on the
 * position is declared as an abstract method and implemented differently by each
 * subclass (POLYMORPHISM).</p>
 *
 * <p>Database mapping: JOINED inheritance. Common columns are in the {@code players}
 * table, position-specific columns in {@code forwards}, {@code defenders} and
 * {@code goalkeepers}. The {@code position} column tells Hibernate which subclass to build.</p>
 */
@Entity
@Table(name = "players",
        uniqueConstraints = @UniqueConstraint(name = "uk_players_team_jersey",
                columnNames = {"team_id", "jersey_number"}))
@Inheritance(strategy = InheritanceType.JOINED)
@DiscriminatorColumn(name = "position", discriminatorType = DiscriminatorType.STRING, length = 20)
public abstract class FootballPlayer implements Comparable<FootballPlayer> {

    public static final int MIN_AGE = 15;
    public static final int MAX_AGE = 45;
    public static final int MIN_JERSEY = 1;
    public static final int MAX_JERSEY = 99;

    // ENCAPSULATION: every field is private and changed only through validating setters.
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "full_name", nullable = false, length = 100)
    private String fullName;

    @Column(name = "age", nullable = false)
    private int age;

    @Column(name = "nationality", nullable = false, length = 60)
    private String nationality;

    @Column(name = "jersey_number", nullable = false)
    private int jerseyNumber;

    /** Market value in millions of euros. */
    @Column(name = "market_value", nullable = false, precision = 10, scale = 2)
    private BigDecimal marketValue;

    @Column(name = "biography", length = 1000)
    private String biography;

    /** Read-only copy of the discriminator column, used only for filtering in queries. */
    @Column(name = "position", insertable = false, updatable = false)
    private String positionCode;

    // ASSOCIATION: many players belong to one team (team_id foreign key). A player
    // without a team is a free agent.
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "team_id")
    private Team team;

    // 1:N - a player has a transfer history. Deleting a player deletes his history.
    @OneToMany(mappedBy = "player", cascade = CascadeType.REMOVE)
    @OrderBy("transferDate DESC")
    private List<Transfer> transfers = new ArrayList<>();

    // N:M with Match through the explicit MatchPlayer join entity.
    @OneToMany(mappedBy = "player", cascade = CascadeType.REMOVE)
    private List<MatchPlayer> appearances = new ArrayList<>();

    /** Required by JPA only. */
    protected FootballPlayer() {
    }

    /** Constructor validation: an object can never exist in an invalid state. */
    protected FootballPlayer(String fullName, int age, String nationality, int jerseyNumber, BigDecimal marketValue) {
        setFullName(fullName);
        setAge(age);
        setNationality(nationality);
        setJerseyNumber(jerseyNumber);
        setMarketValue(marketValue);
    }

    // ------------------------------------------------------------------
    // Abstract behaviour: each position implements it differently
    // ------------------------------------------------------------------

    /** Which position this object represents. */
    public abstract PlayerPosition getPosition();

    /** Position-specific performance score (forwards: goals, defenders: tackles, ...). */
    public abstract double calculatePerformanceScore();

    /** Estimated yearly salary in M EUR. Kept from the original project, now polymorphic. */
    public abstract double calculateAnnualSalary();

    /** Statistics shown on the player page, label -> value, in display order. */
    public abstract Map<String, Integer> getKeyStatistics();

    /** Copies only the statistics that make sense for this position. */
    public abstract void applyStatistics(PlayerStatistics statistics);

    /** Exports the statistics of this player (other fields are 0). */
    public abstract PlayerStatistics toStatistics();

    // ------------------------------------------------------------------
    // Shared behaviour (inherited by every subclass)
    // ------------------------------------------------------------------

    /**
     * OVERLOADING: same name as the abstract method, different parameter list.
     * Returns the performance score per match played.
     */
    public double calculatePerformanceScore(int matchesPlayed) {
        if (matchesPlayed <= 0) {
            return 0;
        }
        return calculatePerformanceScore() / matchesPlayed;
    }

    /** Sets a new market value. */
    public void updateMarketValue(BigDecimal newValue) {
        setMarketValue(newValue);
    }

    /** OVERLOADING: changes the market value by a percentage, e.g. +10 or -25. */
    public void updateMarketValue(double percentChange) {
        BigDecimal factor = BigDecimal.valueOf(1 + percentChange / 100.0);
        setMarketValue(marketValue.multiply(factor).setScale(2, RoundingMode.HALF_UP).max(BigDecimal.ZERO));
    }

    public boolean isFreeAgent() {
        return team == null;
    }

    /** "Erling Haaland" -> "EH", used for the photo placeholder. */
    public String getInitials() {
        StringBuilder sb = new StringBuilder();
        for (String part : fullName.trim().split("\\s+")) {
            if (!part.isEmpty() && sb.length() < 2) {
                sb.append(Character.toUpperCase(part.charAt(0)));
            }
        }
        return sb.toString();
    }

    // ------------------------------------------------------------------
    // Getters and validating setters
    // ------------------------------------------------------------------

    public Long getId() {
        return id;
    }

    public String getFullName() {
        return fullName;
    }

    public void setFullName(String fullName) {
        if (fullName == null || fullName.isBlank()) {
            throw new BusinessValidationException("Player name cannot be empty");
        }
        this.fullName = fullName.trim();
    }

    public int getAge() {
        return age;
    }

    public void setAge(int age) {
        if (age < MIN_AGE || age > MAX_AGE) {
            throw new BusinessValidationException(
                    "Age must be between " + MIN_AGE + " and " + MAX_AGE + ", got " + age);
        }
        this.age = age;
    }

    public String getNationality() {
        return nationality;
    }

    public void setNationality(String nationality) {
        if (nationality == null || nationality.isBlank()) {
            throw new BusinessValidationException("Nationality cannot be empty");
        }
        this.nationality = nationality.trim();
    }

    public int getJerseyNumber() {
        return jerseyNumber;
    }

    public void setJerseyNumber(int jerseyNumber) {
        if (jerseyNumber < MIN_JERSEY || jerseyNumber > MAX_JERSEY) {
            throw new BusinessValidationException(
                    "Jersey number must be between " + MIN_JERSEY + " and " + MAX_JERSEY + ", got " + jerseyNumber);
        }
        this.jerseyNumber = jerseyNumber;
    }

    public BigDecimal getMarketValue() {
        return marketValue;
    }

    public void setMarketValue(BigDecimal marketValue) {
        if (marketValue == null || marketValue.signum() < 0) {
            throw new BusinessValidationException("Market value cannot be negative");
        }
        this.marketValue = marketValue;
    }

    public String getBiography() {
        return biography;
    }

    public void setBiography(String biography) {
        this.biography = (biography == null || biography.isBlank()) ? null : biography.trim();
    }

    public Team getTeam() {
        return team;
    }

    /**
     * Package-private on purpose: only {@link Team#addPlayer} / {@link Team#removePlayer}
     * may change it, so both sides of the relationship always stay in sync.
     */
    void setTeam(Team team) {
        this.team = team;
    }

    public List<Transfer> getTransfers() {
        return Collections.unmodifiableList(transfers);
    }

    public List<MatchPlayer> getAppearances() {
        return Collections.unmodifiableList(appearances);
    }

    // ------------------------------------------------------------------
    // Object methods
    // ------------------------------------------------------------------

    /** Natural order: alphabetical by name. */
    @Override
    public int compareTo(FootballPlayer other) {
        return fullName.compareToIgnoreCase(other.fullName);
    }

    /**
     * Two players are equal when they are the same database row (same id).
     * New, unsaved objects (id == null) are only equal to themselves.
     */
    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof FootballPlayer other)) return false;
        return id != null && id.equals(other.getId());
    }

    /** Constant hash: stays the same before and after the entity is saved and gets an id. */
    @Override
    public int hashCode() {
        return FootballPlayer.class.hashCode();
    }

    @Override
    public String toString() {
        return String.format("%s{id=%d, name='%s', #%d, age=%d, value=%s M EUR}",
                getPosition().getDisplayName(), id, fullName, jerseyNumber, age, marketValue);
    }
}
