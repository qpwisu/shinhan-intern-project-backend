package com.example.stockport.products.dto;

import lombok.Builder;
import lombok.Getter;

import java.util.List;

@Getter
@Builder
public class TradeRankResponse {

    private String  country;     // KR / US
    private String  direction;   // export / import
    private int     limit;
    private List<Item> items;

    @Getter @Builder
    public static class Item {
        private Integer hsCodeId;
        private String  hsCode;
        private String  hsName;
        private Long    totalValue;   // 집계 금액 (원화 환산 등은 선택)
    }
}