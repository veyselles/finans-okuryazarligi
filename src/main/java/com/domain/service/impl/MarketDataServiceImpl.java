package com.domain.service.impl;

import com.domain.model.dto.CollectApi.CollectApiResponse;
import com.domain.model.dto.CollectApi.CollectApiStockDto;
import com.domain.model.entities.HistoricalPrice;
import com.domain.model.entities.Instrument;
import com.domain.repository.HistoricalPriceRepository;
import com.domain.repository.InstrumentRepository;
import com.domain.service.MarketDataService;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value; 
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.ResponseEntity;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.client.RestTemplate;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Service
@RequiredArgsConstructor
public class MarketDataServiceImpl implements MarketDataService {

    @Value("${market.api.key}") 
    private String apiKey;
    private static final String BIST_URL = "https://api.collectapi.com/economy/hisseSenedi";


    private final InstrumentRepository instrumentRepository;
    private final HistoricalPriceRepository historicalPriceRepository;
    private final RestTemplate restTemplate;


    @Scheduled(fixedRate = 14400000) 
    @Transactional
    public void updateBist100Prices() {
        HttpHeaders headers = new HttpHeaders();
        headers.set("authorization", this.apiKey); 
        headers.set("content-type", "application/json");
        HttpEntity<String> entity = new HttpEntity<>(headers);

        ResponseEntity<CollectApiResponse> response = restTemplate.exchange(
                BIST_URL,
                HttpMethod.GET,
                entity,
                CollectApiResponse.class
        );

        if (response.getBody() != null && response.getBody().isSuccess()) {
            for (CollectApiStockDto stockData : response.getBody().getResult()) {
                
                if (stockData.getCode() == null || stockData.getCode().trim().isEmpty()) {
                    continue; 
                }

                Instrument instrument = instrumentRepository.findBySymbol(stockData.getCode())
                        .orElse(new Instrument());

                instrument.setSymbol(stockData.getCode());
                instrument.setName(stockData.getText());
                instrument.setCurrentPrice(BigDecimal.valueOf(stockData.getLastprice()));
                instrument.setInstrumentType(com.domain.model.enums.InstrumentType.STOCK);

                instrumentRepository.save(instrument);
                
                HistoricalPrice history = new HistoricalPrice();
                history.setInstrument(instrument);
                history.setPriceTimestamp(LocalDateTime.now()); 
                
                BigDecimal currentPrice = instrument.getCurrentPrice();
                history.setOpenPrice(currentPrice);
                history.setHighPrice(currentPrice);
                history.setLowPrice(currentPrice);
                history.setClosePrice(currentPrice);
                history.setVolume(0L); 

                historicalPriceRepository.save(history);
            }
            System.out.println("BIST 100 verileri başarıyla çekildi ve veritabanına kaydedildi! 🚀");
        } else {
            System.err.println("API'den veri çekilirken bir hata oluştu.");
        }
    }
}