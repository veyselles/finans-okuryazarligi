package com.domain.service.impl;

import com.domain.exception.InsufficientQuantityException;
import com.domain.exception.InvalidRequestException;
import com.domain.exception.ResourceNotFoundException;
import com.domain.model.entities.Instrument;
import com.domain.model.entities.Portfolio;
import com.domain.model.entities.Transaction;
import com.domain.model.entities.User;
import com.domain.model.enums.CurrencyCode;
import com.domain.model.enums.TransactionType;
import com.domain.repository.InstrumentRepository;
import com.domain.repository.PortfolioRepository;
import com.domain.repository.TransactionRepository;
import com.domain.repository.UserRepository;
import com.domain.service.TradeService;
import com.domain.service.WalletService;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDateTime;

@Service
@RequiredArgsConstructor
public class TradeServiceImpl implements TradeService {

    private final InstrumentRepository instrumentRepository;
    private final WalletService walletService;
    private final TransactionRepository transactionRepository;
    private final PortfolioRepository portfolioRepository;
    private final UserRepository userRepository;

    @Override
    @Transactional
    public void buyInstrument(Long userId, Long instrumentId, BigDecimal quantity) {
        
        if (userId == null || instrumentId == null || quantity == null || quantity.compareTo(BigDecimal.ZERO) <= 0) {
            throw new InvalidRequestException("invalid.trade.parameters");
        }

        Instrument instrument = instrumentRepository.findById(instrumentId)
                .orElseThrow(() -> new ResourceNotFoundException("instrument.not.found", instrumentId));

        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("user.not.found", userId));

        BigDecimal totalAmount = instrument.getCurrentPrice().multiply(quantity);

        walletService.deductBalance(userId, CurrencyCode.TRY, totalAmount);

        Portfolio portfolio = portfolioRepository.findByUserAndInstrument(user, instrument)
                .orElse(new Portfolio()); // Eğer yoksa boş bir nesne yarat

        if (portfolio.getUser() == null) { 
            portfolio.setUser(user);
            portfolio.setInstrument(instrument);
            portfolio.setQuantity(quantity);
            portfolio.setAverageCost(instrument.getCurrentPrice());
        } else { 
            BigDecimal oldQuantity = portfolio.getQuantity();
            BigDecimal newQuantity = oldQuantity.add(quantity);
            
            BigDecimal totalCost = (oldQuantity.multiply(portfolio.getAverageCost()))
                    .add(quantity.multiply(instrument.getCurrentPrice()));
            BigDecimal newAverageCost = totalCost.divide(newQuantity, 4, RoundingMode.HALF_UP);

            portfolio.setQuantity(newQuantity);
            portfolio.setAverageCost(newAverageCost);
        }
        portfolio.setLastUpdated(LocalDateTime.now());
        portfolioRepository.save(portfolio);

        Transaction tx = new Transaction();
        tx.setUser(user);
        tx.setInstrument(instrument);
        tx.setTransactionType(TransactionType.BUY);
        tx.setQuantity(quantity);
        tx.setPrice(instrument.getCurrentPrice());
        tx.setTotalAmount(totalAmount);
        tx.setTransactionDate(LocalDateTime.now());
        
        transactionRepository.save(tx);
    }
    @Override
    @Transactional
    public void sellInstrument(Long userId, Long instrumentId, BigDecimal quantity) {

        if (userId == null || instrumentId == null || quantity == null || quantity.compareTo(BigDecimal.ZERO) <= 0) {
            throw new InvalidRequestException("invalid.trade.parameters");
        }

        Instrument instrument = instrumentRepository.findById(instrumentId)
                .orElseThrow(() -> new ResourceNotFoundException("instrument.not.found", instrumentId));
        User user = userRepository.findById(userId)
        .orElseThrow(() -> new ResourceNotFoundException("user.not.found", userId));

        Portfolio portfolio = portfolioRepository.findByUserAndInstrument(user, instrument)
                .orElseThrow(() -> new ResourceNotFoundException("portfolio.instrument.not.found", userId, instrumentId));

        if (portfolio.getQuantity().compareTo(quantity) < 0) {
            throw new InsufficientQuantityException("insufficient.quantity", portfolio.getQuantity());
        }

        BigDecimal totalRevenue = instrument.getCurrentPrice().multiply(quantity);

        BigDecimal newQuantity = portfolio.getQuantity().subtract(quantity);
        
        if (newQuantity.compareTo(BigDecimal.ZERO) == 0) {
            portfolioRepository.delete(portfolio);
        } else {
            portfolio.setQuantity(newQuantity);
            portfolio.setLastUpdated(LocalDateTime.now());
            portfolioRepository.save(portfolio);
        }

        walletService.addBalance(userId, CurrencyCode.TRY, totalRevenue);

        Transaction tx = new Transaction();
        tx.setUser(user);
        tx.setInstrument(instrument);
        tx.setTransactionType(TransactionType.SELL); 
        tx.setQuantity(quantity);
        tx.setPrice(instrument.getCurrentPrice());
        tx.setTotalAmount(totalRevenue);
        tx.setTransactionDate(LocalDateTime.now());
        
        transactionRepository.save(tx);
    }
}