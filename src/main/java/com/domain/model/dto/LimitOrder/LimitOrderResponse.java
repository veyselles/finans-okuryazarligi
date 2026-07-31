package com.domain.model.dto.LimitOrder;

import com.domain.model.enums.OrderStatus;
import com.domain.model.enums.TransactionType;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Getter
@Setter
@NoArgsConstructor
public class LimitOrderResponse {
    private Long id;
    private Long userId;
    private Long instrumentId;
    private String instrumentName;
    private String instrumentSymbol;
    private TransactionType orderType;
    private BigDecimal targetPrice;
    private BigDecimal quantity;
    private BigDecimal filledQuantity;
    private BigDecimal currentPrice;
    private OrderStatus status;
    private LocalDateTime createdAt;
}
