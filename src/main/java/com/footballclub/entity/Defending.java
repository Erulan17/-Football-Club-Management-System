package com.footballclub.entity;

/**
 * Role interface (kept from the original console project): a player whose main job is defending.
 * Implemented by Defender and Goalkeeper; StatisticsService ranks them by defense score.
 */
public interface Defending {

    /** Records one defensive action (a tackle for a defender, a save for a goalkeeper). */
    void recordDefensiveAction();

    int calculateDefenseScore();
}
