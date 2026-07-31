package com.domain.service;

import java.math.BigDecimal;

public interface TradeService {
    
    void buyInstrument(Long userId, Long instrumentId, BigDecimal quantity);
    void sellInstrument(Long userId, Long instrumentId, BigDecimal quantity);
}