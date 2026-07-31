package com.domain.model.dto.Wallet;

import com.domain.model.enums.CurrencyCode;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Getter
@Setter
@NoArgsConstructor
public class WalletResponse {

    private Long id;
    private CurrencyCode currencyCode;
    private BigDecimal balance;
    private LocalDateTime lastUpdated;

}