package com.footballclub.dto;

import java.time.LocalDateTime;

/**
 * One line of the "Recent activity" feed on the dashboard.
 * Built from transfers, registration requests and finished matches.
 */
public record ActivityItem(LocalDateTime time, String icon, String title, String details, String link) {
}
