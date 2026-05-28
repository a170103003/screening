package com.mitac.screening.kafka.service;

/**
 * Runtime exception that marks screening persistence as failed and triggers transaction rollback.
 */
public class ScreeningPersistenceException extends RuntimeException {

    public ScreeningPersistenceException(String message, Throwable cause) {
        super(message, cause);
    }

    public ScreeningPersistenceException(String message) {
        super(message);
    }
}
