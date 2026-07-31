package com.domain.model.dto.HistoricalPrice;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Getter
@Setter
@NoArgsConstructor
public class HistoricalPriceResponse {

    private Long id;

    private Long instrumentId;

    private LocalDateTime priceTimestamp;

    private BigDecimal openPrice;

    private BigDecimal highPrice;

    private BigDecimal lowPrice;

    private BigDecimal closePrice;

    private Long volume;
}