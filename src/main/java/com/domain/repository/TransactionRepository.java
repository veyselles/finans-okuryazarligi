package com.domain.repository;

import com.domain.model.entities.Instrument;
import com.domain.model.entities.Transaction;
import com.domain.model.entities.User;
import com.domain.model.enums.TransactionType;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;


public interface TransactionRepository extends JpaRepository<Transaction, Long> {

    List<Transaction> findByUser(User user);

    List<Transaction> findByUserId(Long userId);

    List<Transaction> findByInstrument(Instrument instrument);

    List<Transaction> findByTransactionType(TransactionType transactionType);

    List<Transaction> findByUserOrderByTransactionDateDesc(User user);

}