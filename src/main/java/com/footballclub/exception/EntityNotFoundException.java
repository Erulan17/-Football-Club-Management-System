package com.footballclub.exception;

/** Thrown when an entity with the requested id does not exist (HTTP 404). */
public class EntityNotFoundException extends FootballClubException {

    public EntityNotFoundException(String message) {
        super(message);
    }

    /** Overloaded convenience constructor: "Player with id 7 was not found". */
    public EntityNotFoundException(String entityName, Object id) {
        super(entityName + " with id " + id + " was not found");
    }
}
