package com.example.stockport.products.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;

import java.util.List;

@Getter
@Builder
@AllArgsConstructor
public class TradeStatResponse {
    private List<TradeData> kr;
    private List<TradeData> us;

    @Getter
    @Builder
    @AllArgsConstructor
    public static class TradeData {
        private String date;         // ex: "202301"
        private long exportValue;
        private long importValue;
    }
}