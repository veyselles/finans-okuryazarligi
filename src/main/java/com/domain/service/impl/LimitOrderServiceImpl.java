package com.domain.service.impl;

import com.domain.exception.InsufficientBalanceException;
import com.domain.exception.InsufficientQuantityException;
import com.domain.exception.InvalidRequestException;
import com.domain.exception.ResourceNotFoundException;
import com.domain.model.dto.LimitOrder.LimitOrderRequest;
import com.domain.model.dto.LimitOrder.LimitOrderResponse;
import com.domain.model.entities.Instrument;
import com.domain.model.entities.LimitOrder;
import com.domain.model.entities.Portfolio;
import com.domain.model.entities.User;
import com.domain.model.enums.OrderStatus;
import com.domain.model.enums.TransactionType;
import com.domain.repository.InstrumentRepository;
import com.domain.repository.LimitOrderRepository;
import com.domain.repository.PortfolioRepository;
import com.domain.repository.UserRepository;
import com.domain.service.LimitOrderService;
import com.domain.service.NotificationService;
import com.domain.service.TradeService;
import com.domain.service.WalletService;
import lombok.RequiredArgsConstructor;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class LimitOrderServiceImpl implements LimitOrderService {

    private final LimitOrderRepository limitOrderRepository;
    private final InstrumentRepository instrumentRepository;
    private final PortfolioRepository portfolioRepository;
    private final UserRepository userRepository;
    private final WalletService walletService;
    private final TradeService tradeService;
    private final NotificationService notificationService;

    @Override
    @Transactional
    public LimitOrderResponse createLimitOrder(LimitOrderRequest request) {
        if (request == null || request.getUserId() == null || request.getInstrumentId() == null
                || request.getOrderType() == null || request.getTargetPrice() == null || request.getQuantity() == null
                || request.getTargetPrice().compareTo(BigDecimal.ZERO) <= 0
                || request.getQuantity().compareTo(BigDecimal.ZERO) <= 0) {
            throw new InvalidRequestException("invalid.trade.parameters");
        }

        User user = userRepository.findById(request.getUserId())
                .orElseThrow(() -> new ResourceNotFoundException("user.not.found", request.getUserId()));
        Instrument instrument = instrumentRepository.findById(request.getInstrumentId())
                .orElseThrow(() -> new ResourceNotFoundException("instrument.not.found", request.getInstrumentId()));

        BigDecimal estimatedTotal = request.getTargetPrice().multiply(request.getQuantity());

        if (request.getOrderType() == TransactionType.BUY) {
            
            var wallet = walletService.getWallet(user.getId(), com.domain.model.enums.CurrencyCode.TRY);
            if (wallet == null || wallet.getBalance() == null || wallet.getBalance().compareTo(estimatedTotal) < 0) {
                throw new InsufficientBalanceException("insufficient.balance", wallet != null ? wallet.getBalance() : BigDecimal.ZERO, estimatedTotal);
            }
        } else {
            Portfolio portfolio = portfolioRepository.findByUserAndInstrument(user, instrument)
                    .orElseThrow(() -> new ResourceNotFoundException("portfolio.instrument.not.found", user.getId(), instrument.getId()));
            if (portfolio.getQuantity() == null || portfolio.getQuantity().compareTo(request.getQuantity()) < 0) {
                throw new InsufficientQuantityException("insufficient.quantity", portfolio.getQuantity());
            }
        }

        LimitOrder order = new LimitOrder();
        order.setUser(user);
        order.setInstrument(instrument);
        order.setOrderType(request.getOrderType());
        order.setTargetPrice(request.getTargetPrice());
        order.setQuantity(request.getQuantity());
        order.setFilledQuantity(BigDecimal.ZERO);
        order.setStatus(OrderStatus.PENDING);

        LimitOrder saved = limitOrderRepository.save(order);
        return toResponse(saved);
    }

    @Override
    public List<LimitOrderResponse> getUserOrders(Long userId) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("user.not.found", userId));
        return limitOrderRepository.findByUserOrderByCreatedAtDesc(user).stream()
                .map(this::toResponse)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional
    public void cancelOrder(Long userId, Long orderId) {
        LimitOrder order = limitOrderRepository.findById(orderId)
                .orElseThrow(() -> new ResourceNotFoundException("limitorder.not.found", orderId));

        if (order.getUser() == null || !order.getUser().getId().equals(userId)) {
            throw new ResourceNotFoundException("limitorder.not.found", orderId);
        }

        if (order.getStatus() != OrderStatus.PENDING) {
            throw new InvalidRequestException("limitorder.not.pending");
        }

        order.setStatus(OrderStatus.CANCELLED);
        limitOrderRepository.save(order);
    }

    @Override
    @Scheduled(fixedRate = 30000)
    @Transactional
    public void checkAndExecutePendingOrders() {
        List<LimitOrder> pendingOrders = limitOrderRepository.findByStatus(OrderStatus.PENDING);
        for (LimitOrder order : pendingOrders) {
            try {
                executeIfConditionMet(order);
            } catch (Exception e) {
                // Bir emirdeki hata diğer emirlerin işlenmesini engellememeli.
                System.out.println("Limit emir işlenirken hata (orderId=" + order.getId() + "): " + e.getMessage());
            }
        }
    }

    private void executeIfConditionMet(LimitOrder order) {
        Instrument instrument = order.getInstrument();
        if (instrument == null || instrument.getCurrentPrice() == null) {
            return;
        }
        BigDecimal currentPrice = instrument.getCurrentPrice();
        BigDecimal targetPrice = order.getTargetPrice();

        boolean shouldExecute;
        if (order.getOrderType() == TransactionType.BUY) {
            shouldExecute = currentPrice.compareTo(targetPrice) <= 0;
        } else {
            shouldExecute = currentPrice.compareTo(targetPrice) >= 0;
        }

        if (!shouldExecute) {
            return;
        }

        Long userId = order.getUser().getId();
        Long instrumentId = instrument.getId();

        if (order.getOrderType() == TransactionType.BUY) {
            tradeService.buyInstrument(userId, instrumentId, order.getQuantity());
        } else {
            tradeService.sellInstrument(userId, instrumentId, order.getQuantity());
        }

        order.setFilledQuantity(order.getQuantity());
        order.setStatus(OrderStatus.COMPLETED);
        limitOrderRepository.save(order);

        String typeLabel = order.getOrderType() == TransactionType.BUY ? "Alış" : "Satış";
        try {
            notificationService.notifyUser(
                    userId,
                    "Limit emri gerçekleşti",
                    typeLabel + " limit emrin (" + instrument.getSymbol() + ", " + order.getQuantity() + " adet, hedef "
                            + targetPrice + ") güncel fiyat " + currentPrice + " ile gerçekleşti."
            );
        } catch (Exception ignored) {
        }
    }

    private LimitOrderResponse toResponse(LimitOrder order) {
        LimitOrderResponse response = new LimitOrderResponse();
        response.setId(order.getId());
        response.setUserId(order.getUser() != null ? order.getUser().getId() : null);
        response.setInstrumentId(order.getInstrument() != null ? order.getInstrument().getId() : null);
        response.setInstrumentName(order.getInstrument() != null ? order.getInstrument().getName() : null);
        response.setInstrumentSymbol(order.getInstrument() != null ? order.getInstrument().getSymbol() : null);
        response.setOrderType(order.getOrderType());
        response.setTargetPrice(order.getTargetPrice());
        response.setQuantity(order.getQuantity());
        response.setFilledQuantity(order.getFilledQuantity());
        response.setCurrentPrice(order.getInstrument() != null ? order.getInstrument().getCurrentPrice() : null);
        response.setStatus(order.getStatus());
        response.setCreatedAt(order.getCreatedAt());
        return response;
    }
}
