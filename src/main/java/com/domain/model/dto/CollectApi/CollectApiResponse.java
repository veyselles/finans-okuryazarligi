package com.domain.model.dto.CollectApi;



import lombok.Data;
import java.util.List;

@Data
public class CollectApiResponse {
    private boolean success;
    private List<CollectApiStockDto> result;
}