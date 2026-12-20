package com.footballclub.entity;

import java.math.BigDecimal;

/**
 * Factory: the ONLY place that decides which subclass to create for a position.
 * Services work with the abstract FootballPlayer type and never call "new Forward(...)".
 * To add a new position, add the enum constant, the subclass and one case here.
 */
public final class PlayerFactory {

    private PlayerFactory() {
    }

    public static FootballPlayer create(PlayerPosition position, String fullName, int age, String nationality,
                                        int jerseyNumber, BigDecimal marketValue, PlayerStatistics stats) {
        PlayerStatistics s = stats != null ? stats : PlayerStatistics.empty();
        return switch (position) {
            case FORWARD -> new Forward(fullName, age, nationality, jerseyNumber, marketValue,
                    s.goals(), s.assists());
            case DEFENDER -> new Defender(fullName, age, nationality, jerseyNumber, marketValue,
                    s.tackles(), s.interceptions());
            case GOALKEEPER -> new Goalkeeper(fullName, age, nationality, jerseyNumber, marketValue,
                    s.saves(), s.cleanSheets());
        };
    }
}
