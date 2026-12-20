package com.footballclub.entity;

public enum RegistrationStatus {
    PENDING("Pending", "text-bg-warning"),
    APPROVED("Approved", "text-bg-success"),
    REJECTED("Rejected", "text-bg-danger");

    private final String displayName;
    private final String badgeClass;

    RegistrationStatus(String displayName, String badgeClass) {
        this.displayName = displayName;
        this.badgeClass = badgeClass;
    }

    public String getDisplayName() {
        return displayName;
    }

    public String getBadgeClass() {
        return badgeClass;
    }
}
