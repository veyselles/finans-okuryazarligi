package com.domain.model.dto.PortfolioSnapshot;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Getter
@Setter
@NoArgsConstructor
public class PortfolioSnapshotResponse {

    private Long id;

    private Long userId;

    private BigDecimal totalValue;

    private LocalDateTime snapshotTimestamp;

}
