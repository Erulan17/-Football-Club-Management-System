package com.footballclub.dto;

import java.math.BigDecimal;
import java.time.LocalDate;

/** JSON representation of a transfer returned by the REST API. */
public record TransferResponse(Long id, Long playerId, String playerName, String fromTeam, String toTeam,
                               BigDecimal fee, LocalDate transferDate, String notes) {
}
