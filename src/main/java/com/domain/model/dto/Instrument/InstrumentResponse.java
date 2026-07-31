package com.domain.model.dto.Instrument;

import com.domain.model.enums.InstrumentType;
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
public class InstrumentResponse {

    private Long id;
    private String name;
    private String symbol;
    private InstrumentType instrumentType;
    private BigDecimal currentPrice;
    private LocalDateTime lastPriceUpdate;

}
