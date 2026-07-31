package com.domain.exception;

public class BaseException extends RuntimeException {

    private final String code;
    private final Object[] args;

    public BaseException(String message) {
        super(message);
        this.code = null;
        this.args = new Object[0];
    }

    public BaseException(String code, Object... args) {
        super(code); 
        this.code = code;
        this.args = args == null ? new Object[0] : args;
    }

    public String getCode() {
        return code;
    }

    public Object[] getArgs() {
        return args;
    }
}