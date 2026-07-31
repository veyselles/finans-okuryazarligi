package com.domain.model.entities;

import com.domain.model.enums.InstrumentType; // Import ekledik
import jakarta.persistence.*; // Bunu eklemeyi unutma
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.hibernate.annotations.UpdateTimestamp;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Table(name = "INSTRUMENTS")
@Getter
@Setter
@NoArgsConstructor
public class Instrument {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "INSTRUMENT_ID")
    private Long id;

    @Column(name = "NAME", nullable = false, length = 100)
    private String name;

    @Column(name = "SYMBOL", nullable = false, unique = true, length = 20)
    private String symbol;

    @Enumerated(EnumType.STRING) // Veritabanında 'STOCK' veya 'CRYPTO' olarak tutar
    @Column(name = "INSTRUMENT_TYPE", nullable = false, length = 50)
    private InstrumentType instrumentType; // Enum tipine döndürdük

    @Column(name = "CURRENT_PRICE", precision = 15, scale = 4)
    private BigDecimal currentPrice = BigDecimal.ZERO;

    @UpdateTimestamp
    @Column(name = "LAST_PRICE_UPDATE")
    private LocalDateTime lastPriceUpdate;
}