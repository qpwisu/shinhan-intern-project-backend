package com.example.stockport.products.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;

import java.util.Map;

@Getter
@Builder
@AllArgsConstructor
public class ProductDetailResponse {
    private String hsCode;
    private String hsName;
    private String description;
    private Map<String, Integer> sentiment; // ex) {"호재": 30, "악재": 12, "중립": 10}
}