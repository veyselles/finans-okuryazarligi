package com.domain.repository;

import com.domain.model.entities.Instrument;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.Optional;


public interface InstrumentRepository extends JpaRepository<Instrument, Long> {

    Optional<Instrument> findBySymbol(String symbol);

    List<Instrument> findByInstrumentType(String instrumentType);

    List<Instrument> findByNameContainingIgnoreCase(String name);

}