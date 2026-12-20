package com.footballclub.entity;

import com.footballclub.exception.BusinessValidationException;
import jakarta.persistence.*;

import java.math.BigDecimal;
import java.util.LinkedHashMap;
import java.util.Map;

/** INHERITANCE: a Defender IS-A FootballPlayer with tackles and interceptions. */
@Entity
@Table(name = "defenders")
@DiscriminatorValue("DEFENDER")
@PrimaryKeyJoinColumn(name = "player_id")
public class Defender extends FootballPlayer implements Defending {

    @Column(name = "tackles", nullable = false)
    private int tackles;

    @Column(name = "interceptions", nullable = false)
    private int interceptions;

    protected Defender() {
    }

    public Defender(String fullName, int age, String nationality, int jerseyNumber, BigDecimal marketValue,
                    int tackles, int interceptions) {
        super(fullName, age, nationality, jerseyNumber, marketValue);
        setTackles(tackles);
        setInterceptions(interceptions);
    }

    @Override
    public PlayerPosition getPosition() {
        return PlayerPosition.DEFENDER;
    }

    /** POLYMORPHISM: a defender is rated by his defensive work. */
    @Override
    public double calculatePerformanceScore() {
        return calculateDefenseScore();
    }

    @Override
    public double calculateAnnualSalary() {
        return getMarketValue().doubleValue() * 0.1 + (tackles + interceptions) * 0.005;
    }

    @Override
    public Map<String, Integer> getKeyStatistics() {
        Map<String, Integer> stats = new LinkedHashMap<>();
        stats.put("Tackles", tackles);
        stats.put("Interceptions", interceptions);
        stats.put("Defense score", calculateDefenseScore());
        return stats;
    }

    @Override
    public void applyStatistics(PlayerStatistics statistics) {
        setTackles(statistics.tackles());
        setInterceptions(statistics.interceptions());
    }

    @Override
    public PlayerStatistics toStatistics() {
        return new PlayerStatistics(0, 0, tackles, interceptions, 0, 0);
    }

    @Override
    public void recordDefensiveAction() {
        tackles++;
    }

    /** Tackles are worth 2 points, interceptions 3 (an interception stops an attack earlier). */
    @Override
    public int calculateDefenseScore() {
        return tackles * 2 + interceptions * 3;
    }

    public int getTackles() {
        return tackles;
    }

    public void setTackles(int tackles) {
        if (tackles < 0) {
            throw new BusinessValidationException("Tackles cannot be negative");
        }
        this.tackles = tackles;
    }

    public int getInterceptions() {
        return interceptions;
    }

    public void setInterceptions(int interceptions) {
        if (interceptions < 0) {
            throw new BusinessValidationException("Interceptions cannot be negative");
        }
        this.interceptions = interceptions;
    }
}
