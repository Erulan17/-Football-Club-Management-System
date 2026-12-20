package com.footballclub.entity;

/** Life cycle of a match. The badge class is used by the UI to colour the status. */
public enum MatchStatus {
    SCHEDULED("Scheduled", "text-bg-primary"),
    LIVE("Live", "text-bg-danger"),
    FINISHED("Finished", "text-bg-success"),
    POSTPONED("Postponed", "text-bg-warning"),
    CANCELLED("Cancelled", "text-bg-secondary");

    private final String displayName;
    private final String badgeClass;

    MatchStatus(String displayName, String badgeClass) {
        this.displayName = displayName;
        this.badgeClass = badgeClass;
    }

    public String getDisplayName() {
        return displayName;
    }

    public String getBadgeClass() {
        return badgeClass;
    }

    /** A score can only be stored for matches that are being played or are over. */
    public boolean allowsScore() {
        return this == LIVE || this == FINISHED;
    }
}
