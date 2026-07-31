package com.domain.repository;

import com.domain.model.entities.HistoricalPrice;
import com.domain.model.entities.Instrument;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;


public interface HistoricalPriceRepository extends JpaRepository<HistoricalPrice, Long> {

    List<HistoricalPrice> findByInstrument(Instrument instrument);

    List<HistoricalPrice> findByInstrumentOrderByPriceTimestampAsc(Instrument instrument);

    Optional<HistoricalPrice> findTopByInstrumentOrderByPriceTimestampDesc(Instrument instrument);

    List<HistoricalPrice> findByInstrumentAndPriceTimestampBetween(
            Instrument instrument,
            LocalDateTime start,
            LocalDateTime end
    );

}