package com.footballclub.dto;

import java.time.LocalDateTime;

/** JSON representation of a match returned by the REST API. */
public record MatchResponse(Long id, Long homeTeamId, String homeTeam, Long awayTeamId, String awayTeam,
                            LocalDateTime matchDate, String competition, String status,
                            Integer homeGoals, Integer awayGoals, String stadium) {
}
