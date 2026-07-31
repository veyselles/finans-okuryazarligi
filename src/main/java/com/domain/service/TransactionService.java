package com.domain.service;

import com.domain.model.dto.Transaction.TransactionResponse;
import java.util.List;

public interface TransactionService {

    List<TransactionResponse> getTransactionsByUserId(Long userId);
}
