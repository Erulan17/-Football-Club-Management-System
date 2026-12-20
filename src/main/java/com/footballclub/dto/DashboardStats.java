package com.footballclub.dto;

import java.math.BigDecimal;

/** Numbers shown on the admin dashboard and on the home page. */
public record DashboardStats(long totalPlayers, long totalTeams, long totalMatches, long upcomingMatches,
                             long finishedMatches, long pendingRegistrations, long totalTransfers,
                             long totalCoaches, BigDecimal totalMarketValue, BigDecimal totalTransferFees) {
}
