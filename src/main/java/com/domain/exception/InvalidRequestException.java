package com.domain.exception;

public class InvalidRequestException extends BaseException {

    public InvalidRequestException(String code, Object... args) {
        super(code, args);
    }
}
