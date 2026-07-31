package com.domain.service.impl;

import com.domain.exception.ResourceNotFoundException;
import com.domain.model.dto.Transaction.TransactionResponse;
import com.domain.model.entities.Transaction;
import com.domain.model.entities.User;
import com.domain.repository.TransactionRepository;
import com.domain.repository.UserRepository;
import com.domain.service.TransactionService;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class TransactionServiceImpl implements TransactionService {

    private final TransactionRepository transactionRepository;
    private final UserRepository userRepository;

    @Override
    public List<TransactionResponse> getTransactionsByUserId(Long userId) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("user.not.found", userId));

        List<Transaction> transactions = transactionRepository.findByUserOrderByTransactionDateDesc(user);

        return transactions.stream()
                .map(tx -> {
                    TransactionResponse response = new TransactionResponse();
                    response.setId(tx.getId());
                    response.setUserId(tx.getUser().getId());
                    response.setInstrumentId(tx.getInstrument().getId());
                    response.setTransactionType(tx.getTransactionType());
                    response.setQuantity(tx.getQuantity());
                    response.setPrice(tx.getPrice());
                    response.setTotalAmount(tx.getTotalAmount());
                    response.setTransactionDate(tx.getTransactionDate());
                    return response;
                })
                .toList();
    }
}
