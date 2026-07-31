package com.domain.model.dto.LimitOrder;

import com.domain.model.enums.TransactionType;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;

@Getter
@Setter
@NoArgsConstructor
public class LimitOrderRequest {
    private Long userId;
    private Long instrumentId;
    private TransactionType orderType; // BUY veya SELL
    private BigDecimal targetPrice;
    private BigDecimal quantity;
}
