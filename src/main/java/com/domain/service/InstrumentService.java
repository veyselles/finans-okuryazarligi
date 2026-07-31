package com.domain.service;

import com.domain.model.dto.Instrument.HistoricalPriceResponse;
import com.domain.model.dto.Instrument.InstrumentResponse;
import java.util.List;

public interface InstrumentService {

    List<InstrumentResponse> getAllInstruments();

    InstrumentResponse getInstrumentById(Long id);

    List<HistoricalPriceResponse> getHistoricalPrices(Long instrumentId);
}
