package com.domain.service.impl;

import com.domain.exception.ResourceNotFoundException;
import com.domain.model.dto.Instrument.HistoricalPriceResponse;
import com.domain.model.dto.Instrument.InstrumentResponse;
import com.domain.model.entities.HistoricalPrice;
import com.domain.model.entities.Instrument;
import com.domain.repository.HistoricalPriceRepository;
import com.domain.repository.InstrumentRepository;
import com.domain.service.InstrumentService;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class InstrumentServiceImpl implements InstrumentService {

    private final InstrumentRepository instrumentRepository;
    private final HistoricalPriceRepository historicalPriceRepository;

    @Override
    public List<InstrumentResponse> getAllInstruments() {
        return instrumentRepository.findAll()
                .stream()
                .map(this::toResponse)
                .toList();
    }

    @Override
    public InstrumentResponse getInstrumentById(Long id) {
        Instrument instrument = instrumentRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("instrument.not.found", id));
        return toResponse(instrument);
    }

    @Override
    public List<HistoricalPriceResponse> getHistoricalPrices(Long instrumentId) {
        Instrument instrument = instrumentRepository.findById(instrumentId)
                .orElseThrow(() -> new ResourceNotFoundException("instrument.not.found", instrumentId));

        return historicalPriceRepository.findByInstrumentOrderByPriceTimestampAsc(instrument)
                .stream()
                .map(this::toHistoryResponse)
                .toList();
    }

    private HistoricalPriceResponse toHistoryResponse(HistoricalPrice historicalPrice) {
        return new HistoricalPriceResponse(
                historicalPrice.getPriceTimestamp(),
                historicalPrice.getOpenPrice(),
                historicalPrice.getHighPrice(),
                historicalPrice.getLowPrice(),
                historicalPrice.getClosePrice(),
                historicalPrice.getVolume()
        );
    }

    private InstrumentResponse toResponse(Instrument instrument) {
        return new InstrumentResponse(
                instrument.getId(),
                instrument.getName(),
                instrument.getSymbol(),
                instrument.getInstrumentType(),
                instrument.getCurrentPrice(),
                instrument.getLastPriceUpdate()
        );
    }
}
