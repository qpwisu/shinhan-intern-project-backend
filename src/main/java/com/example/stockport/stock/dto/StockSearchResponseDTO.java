package com.example.stockport.stock.dto;

import com.example.stockport.stock.entity.MarketType;
import com.example.stockport.stock.entity.Stock;
import com.example.stockport.stock.entity.StockType;
import lombok.Builder;
import lombok.Data;

import java.util.List;
import java.util.Map;

@Data
@Builder
public class StockSearchResponseDTO {
    private Integer stockId;
    private String currentPrice;
    private String changeRate;
    private String ticker;
    private String companyName;
    private MarketType marketType;
    private List<RelatedProduct> relatedProducts;

    public static StockSearchResponseDTO from(
            Stock stock,
            String currentPrice,
            String changeRate,
            List<RelatedProduct> relatedProducts
    ) {
        return StockSearchResponseDTO.builder()
                .stockId(stock.getStockId())
                .currentPrice(currentPrice)
                .changeRate(changeRate)
                .ticker(stock.getTicker())
                .companyName(stock.getCompanyName())
                .relatedProducts(relatedProducts)
                .build();
    }

    @Data
    @Builder
    public static class RelatedProduct {
        private String hscodeName;
        private StockType relationType;
        private Integer hscodeId;;
        private String hscode;
    }
}
