package com.domain.service.impl;

import com.domain.model.dto.Portfolio.PortfolioResponse;
import com.domain.model.entities.Portfolio;
import com.domain.repository.PortfolioRepository;
import com.domain.service.PortfolioService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class PortfolioServiceImpl implements PortfolioService {

    private final PortfolioRepository portfolioRepository;

    @Override
    public List<PortfolioResponse> getPortfolioByUserId(Long userId) {
        List<Portfolio> portfolios = portfolioRepository.findByUserId(userId);
        return portfolios.stream()
                .map(p -> new PortfolioResponse(
                        p.getUser().getId(),
                        p.getInstrument().getId(),
                        p.getQuantity(),
                        p.getAverageCost(),
                        p.getLastUpdated()
                ))
                .toList();
    }
}
