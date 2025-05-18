package com.example.stockport.products.dto;

import com.example.stockport.stock.entity.MarketType;
import com.example.stockport.stock.entity.StockType;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.experimental.FieldNameConstants;

import java.util.List;

@Getter
@Builder
@NoArgsConstructor
@AllArgsConstructor
@FieldNameConstants
public class ProductSearchResponseDTO {

    /** PK of hscode table */
    private Integer hsCodeId;
    /** 4‑digit HS code */
    private String hsCode;
    /** 품목명 */
    private String hsName;

    /** 연관 종목 목록 (limit 만큼) */
    private List<RelatedStock> relatedStocks;

    /**
     * 연관 종목 DTO – 기존 StockSearchResponseDTO.RelatedProduct 패턴을 그대로 사용하지만
     * 필드가 다르므로 별도 타입으로 선언.
     */
    @Getter
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class RelatedStock {
        private Integer stockId;
        private String  ticker;
        private String  companyName;
        private String  currentPrice;   // Redis 해시값 그대로 문자열로 저장
        private String  changeRate;     // +/-%
        private StockType relationType; // IMPORT / EXPORT 등 (enum 재사용)
        private MarketType marketType; // KOSPI / KOSDAQ 등 (enum 재사용)
    }
}
