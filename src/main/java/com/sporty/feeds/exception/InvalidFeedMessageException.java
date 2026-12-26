package com.sporty.feeds.exception;

/** A provider's message was readable, but its content can't be converted. */
public class InvalidFeedMessageException extends RuntimeException {

    public InvalidFeedMessageException(String message) {
        super(message);
    }
}
