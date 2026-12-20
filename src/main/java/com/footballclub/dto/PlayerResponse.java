package com.footballclub.dto;

import java.math.BigDecimal;
import java.util.Map;

/** JSON representation of a player returned by the REST API. */
public record PlayerResponse(Long id, String fullName, int age, String nationality, String position,
                             int jerseyNumber, BigDecimal marketValue, Long teamId, String teamName,
                             double performanceScore, Map<String, Integer> statistics, String biography) {
}
