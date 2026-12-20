package com.footballclub.exception;

/** Thrown when a unique business rule would be broken, e.g. two teams with the same name (HTTP 409). */
public class DuplicateEntityException extends FootballClubException {

    public DuplicateEntityException(String message) {
        super(message);
    }
}
