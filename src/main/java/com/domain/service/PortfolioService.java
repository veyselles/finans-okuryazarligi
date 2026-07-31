package com.domain.service;

import com.domain.model.dto.Portfolio.PortfolioResponse;
import java.util.List;

public interface PortfolioService {

    List<PortfolioResponse> getPortfolioByUserId(Long userId);
}
