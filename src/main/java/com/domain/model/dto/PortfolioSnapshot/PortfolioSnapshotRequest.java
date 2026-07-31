package com.domain.model.dto.PortfolioSnapshot;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;

@Getter
@Setter
@NoArgsConstructor
public class PortfolioSnapshotRequest {

    private Long userId;

    private BigDecimal totalValue;

}