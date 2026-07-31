package com.domain.model.entities;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Table(name = "HISTORICAL_PRICES", uniqueConstraints = @UniqueConstraint(columnNames = {"INSTRUMENT_ID", "PRICE_TIMESTAMP"}))
@Getter
@Setter
@NoArgsConstructor
public class HistoricalPrice {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "PRICE_ID")
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "INSTRUMENT_ID", nullable = false)
    private Instrument instrument;

    @Column(name = "PRICE_TIMESTAMP", nullable = false)
    private LocalDateTime priceTimestamp;

    @Column(name = "OPEN_PRICE", precision = 15, scale = 4, nullable = false)
    private BigDecimal openPrice;

    @Column(name = "HIGH_PRICE", precision = 15, scale = 4, nullable = false)
    private BigDecimal highPrice;

    @Column(name = "LOW_PRICE", precision = 15, scale = 4, nullable = false)
    private BigDecimal lowPrice;

    @Column(name = "CLOSE_PRICE", precision = 15, scale = 4, nullable = false)
    private BigDecimal closePrice;

    @Column(name = "VOLUME")
    private Long volume = 0L;
}