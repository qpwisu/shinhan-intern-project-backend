package com.example.stockport.stock.dto;

import com.example.stockport.stock.entity.MarketType;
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
    private MarketType marketType;
}