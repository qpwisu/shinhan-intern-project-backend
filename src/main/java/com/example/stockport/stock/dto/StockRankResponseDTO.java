package com.example.stockport.stock.dto;

import lombok.Builder;
import lombok.Getter;

@Getter
@Builder
public class StockRankResponseDTO {
    private Integer stockId;
    private String ticker;
    private String companyName;
    private String currentPrice;
    private String changeRate;
    private String volume;
}