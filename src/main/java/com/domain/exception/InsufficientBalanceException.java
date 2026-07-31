package com.domain.exception;

// Kullanıcının cüzdan bakiyesi, yapmak istediği alım işlemine yetmediğinde
// fırlatılır. HTTP 400 döner ve gerçek mesaj (ör. "Yetersiz bakiye! Mevcut: ...")
// artık kullanıcıya ulaşıyor.
public class InsufficientBalanceException extends BaseException {

    public InsufficientBalanceException(String code, Object... args) {
        super(code, args);
    }
}
