package com.domain.model.dto.CollectApi;

import com.fasterxml.jackson.annotation.JsonAlias;
import lombok.Data;

@Data
public class CollectApiStockDto {
    
    // hisse veya code olarak apidan almak içib
    @JsonAlias({"hisse", "code"})
    private String code;       
    
    private String text;       
    private Double lastprice;  
    private Double rate;       
}