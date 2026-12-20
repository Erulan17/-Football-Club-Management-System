package com.footballclub.mapper;

import com.footballclub.dto.TeamForm;
import com.footballclub.dto.TeamResponse;
import com.footballclub.entity.Team;

public final class TeamMapper {

    private TeamMapper() {
    }

    public static TeamResponse toResponse(Team t) {
        return new TeamResponse(t.getId(), t.getName(), t.getShortName(), t.getCountry(), t.getFoundedYear(),
                t.getBudget(),
                t.getCoach() != null ? t.getCoach().getFullName() : null,
                t.getStadium() != null ? t.getStadium().getName() : null,
                t.getSquadSize(), t.getSquadValue());
    }

    public static TeamForm toForm(Team t) {
        TeamForm form = new TeamForm();
        form.setId(t.getId());
        form.setName(t.getName());
        form.setShortName(t.getShortName());
        form.setCountry(t.getCountry());
        form.setFoundedYear(t.getFoundedYear());
        form.setBudget(t.getBudget());
        form.setPrimaryColor(t.getPrimaryColor());
        form.setCoachId(t.getCoach() != null ? t.getCoach().getId() : null);
        form.setStadiumId(t.getStadium() != null ? t.getStadium().getId() : null);
        return form;
    }
}
