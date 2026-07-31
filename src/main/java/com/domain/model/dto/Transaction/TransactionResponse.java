package com.domain.model.dto.Transaction;

import com.domain.model.enums.TransactionType;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Getter
@Setter
@NoArgsConstructor
public class TransactionResponse {

    private Long id;

    private Long userId;

    private Long instrumentId;

    private TransactionType transactionType;

    private BigDecimal quantity;

    private BigDecimal price;

    private BigDecimal totalAmount;

    private LocalDateTime transactionDate;
}