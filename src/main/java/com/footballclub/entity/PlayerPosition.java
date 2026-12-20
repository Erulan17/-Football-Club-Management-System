package com.footballclub.entity;

/**
 * Player positions. The enum name is also stored in the "position" discriminator
 * column of the players table, so FORWARD rows are loaded as {@link Forward} objects.
 */
public enum PlayerPosition {
    GOALKEEPER("Goalkeeper"),
    DEFENDER("Defender"),
    FORWARD("Forward");

    private final String displayName;

    PlayerPosition(String displayName) {
        this.displayName = displayName;
    }

    public String getDisplayName() {
        return displayName;
    }
}
