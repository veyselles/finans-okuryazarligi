package com.domain.exception;

// Bir kayıt (kullanıcı, enstrüman, görev, cüzdan, işlem...) ID/anahtar ile
// bulunamadığında fırlatılır. GlobalExceptionHandler bunu HTTP 404'e çevirir.
public class ResourceNotFoundException extends BaseException {

    // Yeni constructor: mesaj anahtarı ile fırlatma
    public ResourceNotFoundException(String code, Object... args) {
        super(code, args);
    }
}
