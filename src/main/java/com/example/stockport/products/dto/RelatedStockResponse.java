package com.example.stockport.products.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;

import java.util.List;

@Getter
@Builder
@AllArgsConstructor
public class RelatedStockResponse {
    private List<StockInfo> kr;
    private List<StockInfo> us;

    @Getter
    @Builder
    @AllArgsConstructor
    public static class StockInfo {
        private int stockId;
        private String ticker;
        private String name;
        private String companyOverview;
        private Float corr;
    }
}