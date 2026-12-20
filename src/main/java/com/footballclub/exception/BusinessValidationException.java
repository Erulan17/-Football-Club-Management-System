package com.footballclub.exception;

/** Thrown when input breaks a business rule that annotations cannot express (HTTP 400). */
public class BusinessValidationException extends FootballClubException {

    public BusinessValidationException(String message) {
        super(message);
    }
}
