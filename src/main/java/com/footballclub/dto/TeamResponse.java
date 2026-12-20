package com.footballclub.dto;

import java.math.BigDecimal;

/** JSON representation of a team returned by the REST API. */
public record TeamResponse(Long id, String name, String shortName, String country, Integer foundedYear,
                           BigDecimal budget, String coach, String stadium, int squadSize,
                           BigDecimal squadValue) {
}
