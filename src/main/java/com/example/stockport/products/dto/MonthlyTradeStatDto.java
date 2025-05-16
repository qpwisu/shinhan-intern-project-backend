package com.example.stockport.products.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;

@Getter
@Builder
@AllArgsConstructor
public class MonthlyTradeStatDto {
    private String month;        // e.g. "2024-01"
    private Long krImport;      // 한국 수입
    private Long krExport;      // 한국 수출
    private Long usImport;      // 미국 수입
    private Long usExport;      // 미국 수출
}
