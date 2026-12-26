package com.sporty.feeds.exception;

import lombok.Getter;

/** Base for every exception this service throws on purpose. */
@Getter
public abstract class AppException extends RuntimeException {

    private final ErrorCode errorCode;

    protected AppException(ErrorCode errorCode, String message) {
        super(message);
        this.errorCode = errorCode;
    }
}
