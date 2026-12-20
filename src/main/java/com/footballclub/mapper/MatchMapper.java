package com.footballclub.mapper;

import com.footballclub.dto.MatchForm;
import com.footballclub.dto.MatchResponse;
import com.footballclub.entity.Match;
import com.footballclub.entity.Stadium;

public final class MatchMapper {

    private MatchMapper() {
    }

    public static MatchResponse toResponse(Match m) {
        Stadium venue = m.getVenue();
        return new MatchResponse(m.getId(),
                m.getHomeTeam().getId(), m.getHomeTeam().getName(),
                m.getAwayTeam().getId(), m.getAwayTeam().getName(),
                m.getMatchDate(), m.getCompetition(), m.getStatus().name(),
                m.getScore().getHomeGoals(), m.getScore().getAwayGoals(),
                venue != null ? venue.getName() : null);
    }

    public static MatchForm toForm(Match m) {
        MatchForm form = new MatchForm();
        form.setId(m.getId());
        form.setHomeTeamId(m.getHomeTeam().getId());
        form.setAwayTeamId(m.getAwayTeam().getId());
        form.setStadiumId(m.getStadium() != null ? m.getStadium().getId() : null);
        form.setMatchDate(m.getMatchDate());
        form.setCompetition(m.getCompetition());
        form.setStatus(m.getStatus());
        form.setHomeGoals(m.getScore().getHomeGoals());
        form.setAwayGoals(m.getScore().getAwayGoals());
        return form;
    }
}
