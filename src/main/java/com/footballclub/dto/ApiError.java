package com.footballclub.dto;

import java.time.LocalDateTime;
import java.util.Map;

/** Uniform JSON error body returned by the REST API for every error. */
public record ApiError(LocalDateTime timestamp, int status, String error, String message, String path,
                       Map<String, String> fieldErrors) {
}
