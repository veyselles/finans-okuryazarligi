package com.domain.controller;

import com.domain.model.dto.Transaction.TransactionRequest;
import com.domain.service.TradeService;

import java.util.Locale;

import org.springframework.context.MessageSource;
import org.springframework.context.i18n.LocaleContextHolder;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/trade")
public class TradeController {

private final TradeService tradeService;
private final MessageSource messageSource;

public TradeController(TradeService tradeService, MessageSource messageSource) {
    this.tradeService = tradeService;
    this.messageSource = messageSource;
}

    @PostMapping("/buy")
    public ResponseEntity<String> buyInstrument(@RequestBody TransactionRequest request) {
        tradeService.buyInstrument(
            request.getUserId(), 
            request.getInstrumentId(), 
            request.getQuantity());

        Locale locale = LocaleContextHolder.getLocale(); 
        String message = messageSource.getMessage("trade.buy.success", null, locale);
        return ResponseEntity.ok(message);    }
    

        @PostMapping("/sell")
    public ResponseEntity<String> sellInstrument(@RequestBody TransactionRequest request) {
        tradeService.sellInstrument(
                request.getUserId(),
                request.getInstrumentId(),
                request.getQuantity());

        Locale locale = LocaleContextHolder.getLocale();
        String message = messageSource.getMessage("trade.sell.success", null, locale);
        return ResponseEntity.ok(message);
    }
}