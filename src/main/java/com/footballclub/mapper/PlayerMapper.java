package com.footballclub.mapper;

import com.footballclub.dto.PlayerForm;
import com.footballclub.dto.PlayerResponse;
import com.footballclub.entity.FootballPlayer;
import com.footballclub.entity.PlayerStatistics;

/** Converts between the FootballPlayer entity and its DTOs. Stateless, so only static methods. */
public final class PlayerMapper {

    private PlayerMapper() {
    }

    public static PlayerResponse toResponse(FootballPlayer p) {
        return new PlayerResponse(p.getId(), p.getFullName(), p.getAge(), p.getNationality(),
                p.getPosition().name(), p.getJerseyNumber(), p.getMarketValue(),
                p.getTeam() != null ? p.getTeam().getId() : null,
                p.getTeam() != null ? p.getTeam().getName() : null,
                p.calculatePerformanceScore(), p.getKeyStatistics(), p.getBiography());
    }

    /** Fills a form with the current values, used by the "Edit player" page. */
    public static PlayerForm toForm(FootballPlayer p) {
        PlayerForm form = new PlayerForm();
        form.setId(p.getId());
        form.setFullName(p.getFullName());
        form.setAge(p.getAge());
        form.setNationality(p.getNationality());
        form.setPosition(p.getPosition());
        form.setJerseyNumber(p.getJerseyNumber());
        form.setMarketValue(p.getMarketValue());
        form.setTeamId(p.getTeam() != null ? p.getTeam().getId() : null);
        form.setBiography(p.getBiography());
        PlayerStatistics s = p.toStatistics();
        form.setGoals(s.goals());
        form.setAssists(s.assists());
        form.setTackles(s.tackles());
        form.setInterceptions(s.interceptions());
        form.setSaves(s.saves());
        form.setCleanSheets(s.cleanSheets());
        return form;
    }
}
