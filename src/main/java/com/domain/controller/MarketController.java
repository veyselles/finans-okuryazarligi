package com.domain.controller;

import com.domain.service.MarketDataService;
import lombok.RequiredArgsConstructor;
import org.springframework.context.MessageSource;
import org.springframework.context.i18n.LocaleContextHolder;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Locale;

@RestController
@RequestMapping("/api/market")
@RequiredArgsConstructor
public class MarketController {

    private final MarketDataService marketDataService;
    private final MessageSource messageSource;

    @PostMapping("/update-prices")
    public ResponseEntity<String> updatePrices() {
        marketDataService.updateBist100Prices();
        Locale locale = LocaleContextHolder.getLocale();
        String successMessage = messageSource.getMessage("market.update.success", null, locale);

        return ResponseEntity.ok(successMessage);
    }
}