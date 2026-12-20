package com.footballclub.entity;

import com.footballclub.exception.BusinessValidationException;
import jakarta.persistence.*;

import java.math.BigDecimal;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * INHERITANCE: a Forward IS-A FootballPlayer and also implements the Scorer role.
 * Its own columns (goals, assists) are stored in the "forwards" table.
 */
@Entity
@Table(name = "forwards")
@DiscriminatorValue("FORWARD")
@PrimaryKeyJoinColumn(name = "player_id")
public class Forward extends FootballPlayer implements Scorer {

    @Column(name = "goals", nullable = false)
    private int goals;

    @Column(name = "assists", nullable = false)
    private int assists;

    protected Forward() {
    }

    public Forward(String fullName, int age, String nationality, int jerseyNumber, BigDecimal marketValue,
                   int goals, int assists) {
        super(fullName, age, nationality, jerseyNumber, marketValue);
        setGoals(goals);
        setAssists(assists);
    }

    @Override
    public PlayerPosition getPosition() {
        return PlayerPosition.FORWARD;
    }

    /** POLYMORPHISM: a forward is rated by goals (4 points) and assists (3 points). */
    @Override
    public double calculatePerformanceScore() {
        return goals * 4.0 + assists * 3.0;
    }

    @Override
    public double calculateAnnualSalary() {
        return getMarketValue().doubleValue() * 0.1 + goals * 0.05 + assists * 0.02;
    }

    @Override
    public Map<String, Integer> getKeyStatistics() {
        Map<String, Integer> stats = new LinkedHashMap<>();
        stats.put("Goals", goals);
        stats.put("Assists", assists);
        stats.put("Goal contributions", getGoalContributions());
        return stats;
    }

    @Override
    public void applyStatistics(PlayerStatistics statistics) {
        setGoals(statistics.goals());
        setAssists(statistics.assists());
    }

    @Override
    public PlayerStatistics toStatistics() {
        return new PlayerStatistics(goals, assists, 0, 0, 0, 0);
    }

    @Override
    public void scoreGoal() {
        goals++;
    }

    @Override
    public int getGoals() {
        return goals;
    }

    public void setGoals(int goals) {
        if (goals < 0) {
            throw new BusinessValidationException("Goals cannot be negative");
        }
        this.goals = goals;
    }

    @Override
    public int getAssists() {
        return assists;
    }

    public void setAssists(int assists) {
        if (assists < 0) {
            throw new BusinessValidationException("Assists cannot be negative");
        }
        this.assists = assists;
    }
}
