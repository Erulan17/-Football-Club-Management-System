package com.footballclub.entity;

/**
 * Role interface (kept from the original console project): a player who scores goals.
 * StatisticsService builds the "top scorers" table from every player that implements it.
 */
public interface Scorer {

    int getGoals();

    int getAssists();

    /** Records one goal (used when a goal is added from the admin panel). */
    void scoreGoal();

    /** Goal contributions = goals + assists. Default method: shared implementation in an interface. */
    default int getGoalContributions() {
        return getGoals() + getAssists();
    }
}
