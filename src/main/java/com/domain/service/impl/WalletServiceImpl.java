package com.domain.service.impl;

import com.domain.exception.InsufficientBalanceException;
import com.domain.exception.ResourceNotFoundException;
import com.domain.model.dto.Wallet.WalletResponse;
import com.domain.model.entities.User;
import com.domain.model.entities.Wallet;
import com.domain.model.enums.CurrencyCode;
import com.domain.repository.UserRepository;
import com.domain.repository.WalletRepository;
import com.domain.service.WalletService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Service
@RequiredArgsConstructor
public class WalletServiceImpl implements WalletService {

    private final WalletRepository walletRepository;
    private final UserRepository userRepository;

    @Override
    @Transactional
    public void createWalletForUser(Long userId) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("user.not.found", userId));

        Wallet wallet = new Wallet();
        wallet.setUser(user); 
        wallet.setCurrencyCode(CurrencyCode.TRY);
        wallet.setBalance(new BigDecimal("10000.00")); 
        wallet.setLastUpdated(LocalDateTime.now());

        walletRepository.save(wallet);
    }

    @Override
    @Transactional
    public void addBalance(Long userId, CurrencyCode currencyCode, BigDecimal amount) {
        Wallet wallet = walletRepository.findByUserIdAndCurrencyCodeLocked(userId, currencyCode)
                .orElseThrow(() -> new ResourceNotFoundException("wallet.not.found", userId, currencyCode));

        wallet.setBalance(wallet.getBalance().add(amount));
        wallet.setLastUpdated(LocalDateTime.now());
        
        walletRepository.save(wallet);
    }

    @Override
    @Transactional
    public void deductBalance(Long userId, CurrencyCode currencyCode, BigDecimal amount) {
        Wallet wallet = walletRepository.findByUserIdAndCurrencyCodeLocked(userId, currencyCode)
                .orElseThrow(() -> new ResourceNotFoundException("wallet.not.found", userId, currencyCode));

        if (wallet.getBalance().compareTo(amount) < 0) {
        throw new InsufficientBalanceException("insufficient.balance", wallet.getBalance(), amount);
        }

        wallet.setBalance(wallet.getBalance().subtract(amount));
        wallet.setLastUpdated(LocalDateTime.now());
        
        walletRepository.save(wallet);
    }

    @Override
    public WalletResponse getWallet(Long userId, CurrencyCode currencyCode) {
        Wallet wallet = walletRepository.findByUserIdAndCurrencyCode(userId, currencyCode)
                .orElseThrow(() -> new ResourceNotFoundException("wallet.for_user_not_found", userId, currencyCode));

        WalletResponse response = new WalletResponse();
        response.setId(wallet.getWalletId());
        response.setCurrencyCode(wallet.getCurrencyCode());
        response.setBalance(wallet.getBalance());
        response.setLastUpdated(wallet.getLastUpdated());
        return response;
    }
}