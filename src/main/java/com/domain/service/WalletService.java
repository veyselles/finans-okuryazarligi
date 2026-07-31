package com.domain.service;

import com.domain.model.dto.Wallet.WalletResponse;
import com.domain.model.enums.CurrencyCode;
import java.math.BigDecimal;

public interface WalletService {
    
    void createWalletForUser(Long userId);

    void addBalance(Long userId, CurrencyCode currencyCode, BigDecimal amount);

    void deductBalance(Long userId, CurrencyCode currencyCode, BigDecimal amount);

    WalletResponse getWallet(Long userId, CurrencyCode currencyCode);
}
