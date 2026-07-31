package com.domain.exception;

// Kullanıcı, portföyünde sahip olduğundan daha fazla miktarda enstrüman satmaya
// çalıştığında fırlatılır. HTTP 400 döner.
public class InsufficientQuantityException extends BaseException {

    public InsufficientQuantityException(String code, Object... args) {
        super(code, args);
    }
}
