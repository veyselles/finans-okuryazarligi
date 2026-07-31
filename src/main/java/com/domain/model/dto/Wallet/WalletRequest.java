package com.domain.model.dto.Wallet;

import com.domain.model.enums.CurrencyCode;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
public class WalletRequest {

    private Long userId;
    private CurrencyCode currencyCode;

}