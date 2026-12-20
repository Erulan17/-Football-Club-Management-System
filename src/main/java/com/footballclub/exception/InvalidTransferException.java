package com.footballclub.exception;

/** Thrown when a transfer breaks a rule, e.g. moving a player to the team he already plays for (HTTP 422). */
public class InvalidTransferException extends FootballClubException {

    public InvalidTransferException(String message) {
        super(message);
    }
}
