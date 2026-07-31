package com.domain.exception;

// Zaten var olan bir kaydın tekrar oluşturulmaya çalışılması durumunda fırlatılır
// (ör. aynı e-posta ile ikinci kez kayıt, aynı görevi ikinci kez kabul etme).
// GlobalExceptionHandler bunu HTTP 409 (Conflict) yapar.
public class DuplicateResourceException extends BaseException {

    public DuplicateResourceException(String code, Object... args) {
        super(code, args);
    }
}
