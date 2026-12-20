package com.footballclub.entity;

/**
 * Immutable value object that carries every position-specific statistic.
 * Each player subclass reads only the fields it understands (see applyStatistics).
 */
public record PlayerStatistics(int goals, int assists,
                               int tackles, int interceptions,
                               int saves, int cleanSheets) {

    public PlayerStatistics {
        if (goals < 0 || assists < 0 || tackles < 0 || interceptions < 0 || saves < 0 || cleanSheets < 0) {
            throw new IllegalArgumentException("Statistics cannot be negative");
        }
    }

    public static PlayerStatistics empty() {
        return new PlayerStatistics(0, 0, 0, 0, 0, 0);
    }
}
