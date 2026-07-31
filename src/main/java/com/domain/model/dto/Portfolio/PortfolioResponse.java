package com.domain.model.dto.Portfolio;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class PortfolioResponse {

    private Long userId;
    private Long instrumentId;
    private BigDecimal quantity;
    private BigDecimal averageCost;
    private LocalDateTime lastUpdated;

}