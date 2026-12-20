package com.footballclub.entity;

import java.util.Comparator;

/**
 * Reusable sort orders for players (kept from the original console project).
 * Comparator objects are an example of the Strategy idea: the sorting algorithm
 * stays the same, only the comparison rule changes.
 */
public final class PlayerComparators {

    private PlayerComparators() {
    }

    public static final Comparator<FootballPlayer> BY_NAME =
            Comparator.comparing(FootballPlayer::getFullName, String.CASE_INSENSITIVE_ORDER);

    public static final Comparator<FootballPlayer> BY_VALUE_DESC =
            Comparator.comparing(FootballPlayer::getMarketValue).reversed();

    /** Multi-criteria: age ascending, then name. */
    public static final Comparator<FootballPlayer> BY_AGE_THEN_NAME =
            Comparator.comparingInt(FootballPlayer::getAge).thenComparing(BY_NAME);

    /** Uses the polymorphic calculatePerformanceScore() of each subclass. */
    public static final Comparator<FootballPlayer> BY_PERFORMANCE_DESC =
            Comparator.<FootballPlayer>comparingDouble(FootballPlayer::calculatePerformanceScore).reversed();
}
