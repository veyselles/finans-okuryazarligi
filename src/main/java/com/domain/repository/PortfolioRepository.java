package com.domain.repository;

import com.domain.model.entities.Instrument;
import com.domain.model.entities.Portfolio;
import com.domain.model.entities.User;
import com.domain.model.keys.PortfolioId;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;


public interface PortfolioRepository extends JpaRepository<Portfolio, PortfolioId> {

    Optional<Portfolio> findByUserAndInstrument(User user, Instrument instrument);

    List<Portfolio> findByUser(User user);

    List<Portfolio> findByInstrument(Instrument instrument);

    List<Portfolio> findByUserId(Long userId);

}