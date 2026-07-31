package com.domain.repository;

import com.domain.model.entities.Instrument;
import com.domain.model.entities.User;
import com.domain.model.entities.Watchlist;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface WatchlistRepository extends JpaRepository<Watchlist, Long> {

    List<Watchlist> findByUser(User user);

    List<Watchlist> findByUserId(Long userId);

    Optional<Watchlist> findByUserAndInstrument(User user, Instrument instrument);

    List<Watchlist> findByInstrument(Instrument instrument);

    Optional<Watchlist> findByUserIdAndInstrumentName(Long userId, String instrumentName);

}