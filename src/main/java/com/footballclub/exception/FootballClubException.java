package com.footballclub.exception;

/**
 * Base class of all business exceptions in the application.
 * Abstract: nobody throws a "generic" football exception, only a concrete subclass.
 * Unchecked (extends RuntimeException) so that @Transactional rolls back automatically.
 */
public abstract class FootballClubException extends RuntimeException {

    protected FootballClubException(String message) {
        super(message);
    }
}
