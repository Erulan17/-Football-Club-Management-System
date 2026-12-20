package com.footballclub.dto;

import java.time.LocalDateTime;

/** JSON representation of a registration request returned by the REST API. */
public record RegistrationResponse(Long id, String fullName, int age, String position, String email,
                                   String phone, String status, LocalDateTime createdAt, String adminNote) {
}
