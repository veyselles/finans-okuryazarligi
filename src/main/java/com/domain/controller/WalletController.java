package com.domain.controller;

import com.domain.model.enums.CurrencyCode;
import com.domain.service.WalletService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/wallets")
@RequiredArgsConstructor
public class WalletController {

    private final WalletService walletService;

    @GetMapping("/{userId}")
    public ResponseEntity<?> getWallet(
            @PathVariable Long userId,
            @RequestParam(defaultValue = "TRY") CurrencyCode currency) {
        return ResponseEntity.ok(walletService.getWallet(userId, currency));
    }
}
