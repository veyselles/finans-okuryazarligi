package com.domain.exception;

// Giriş (login) sırasında e-posta/şifre hatalı olduğunda fırlatılır.
// GlobalExceptionHandler bunu HTTP 401'e çevirir.
public class InvalidCredentialsException extends BaseException {

    public InvalidCredentialsException(String code, Object... args) {
        super(code, args);
    }
}
