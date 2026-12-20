package com.footballclub.validation;

/** Implemented by every form that has a home team and an away team. */
public interface HasTeams {

    Long getHomeTeamId();

    Long getAwayTeamId();
}
