package com.footballclub.entity;

import com.footballclub.exception.BusinessValidationException;
import jakarta.persistence.*;

import java.math.BigDecimal;
import java.util.LinkedHashMap;
import java.util.Map;

/** INHERITANCE: a Goalkeeper IS-A FootballPlayer with saves and clean sheets. */
@Entity
@Table(name = "goalkeepers")
@DiscriminatorValue("GOALKEEPER")
@PrimaryKeyJoinColumn(name = "player_id")
public class Goalkeeper extends FootballPlayer implements Defending {

    @Column(name = "saves", nullable = false)
    private int saves;

    @Column(name = "clean_sheets", nullable = false)
    private int cleanSheets;

    protected Goalkeeper() {
    }

    public Goalkeeper(String fullName, int age, String nationality, int jerseyNumber, BigDecimal marketValue,
                      int saves, int cleanSheets) {
        super(fullName, age, nationality, jerseyNumber, marketValue);
        setSaves(saves);
        setCleanSheets(cleanSheets);
    }

    @Override
    public PlayerPosition getPosition() {
        return PlayerPosition.GOALKEEPER;
    }

    /** POLYMORPHISM: a goalkeeper is rated by saves and, above all, clean sheets. */
    @Override
    public double calculatePerformanceScore() {
        return calculateDefenseScore();
    }

    @Override
    public double calculateAnnualSalary() {
        return getMarketValue().doubleValue() * 0.1 + cleanSheets * 0.02;
    }

    @Override
    public Map<String, Integer> getKeyStatistics() {
        Map<String, Integer> stats = new LinkedHashMap<>();
        stats.put("Saves", saves);
        stats.put("Clean sheets", cleanSheets);
        stats.put("Defense score", calculateDefenseScore());
        return stats;
    }

    @Override
    public void applyStatistics(PlayerStatistics statistics) {
        setSaves(statistics.saves());
        setCleanSheets(statistics.cleanSheets());
    }

    @Override
    public PlayerStatistics toStatistics() {
        return new PlayerStatistics(0, 0, 0, 0, saves, cleanSheets);
    }

    @Override
    public void recordDefensiveAction() {
        saves++;
    }

    /** One point per save, five per clean sheet. */
    @Override
    public int calculateDefenseScore() {
        return saves + cleanSheets * 5;
    }

    public int getSaves() {
        return saves;
    }

    public void setSaves(int saves) {
        if (saves < 0) {
            throw new BusinessValidationException("Saves cannot be negative");
        }
        this.saves = saves;
    }

    public int getCleanSheets() {
        return cleanSheets;
    }

    public void setCleanSheets(int cleanSheets) {
        if (cleanSheets < 0) {
            throw new BusinessValidationException("Clean sheets cannot be negative");
        }
        this.cleanSheets = cleanSheets;
    }
}
