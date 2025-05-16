package com.example.stockport.products.dto;

import lombok.Builder;
import lombok.Getter;

import java.util.List;
// TradeRankResponse.java
@Getter
@Builder
public class TradeRankResponse {

    private String  country;
    private String  direction;
    private int     limit;
    private List<Item> items;

    @Getter @Builder
    public static class Item {
        private Integer hsCodeId;
        private String  hsCode;
        private String  hsName;
        private Long    exportValue;   // ← 추가
        private Long    importValue;   // ← 추가
    }
}