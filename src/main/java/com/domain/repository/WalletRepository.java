package com.domain.repository;

import com.domain.model.entities.User;
import com.domain.model.entities.Wallet;
import com.domain.model.enums.CurrencyCode;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface WalletRepository extends JpaRepository<Wallet, Long> {

    Optional<Wallet> findByUserAndCurrencyCode(User user, CurrencyCode currencyCode);

    List<Wallet> findByUser(User user);

    Optional<Wallet> findByUserIdAndCurrencyCode(Long userId, CurrencyCode currencyCode);

    List<Wallet> findByUserId(Long userId);

    List<Wallet> findByCurrencyCode(CurrencyCode currencyCode);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("SELECT w FROM Wallet w WHERE w.user.id = :userId AND w.currencyCode = :currencyCode")
    Optional<Wallet> findByUserIdAndCurrencyCodeLocked(@Param("userId") Long userId, @Param("currencyCode") CurrencyCode currencyCode);

}