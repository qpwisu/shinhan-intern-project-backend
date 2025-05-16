package com.example.stockport.stock.dto;

import lombok.Builder;
import lombok.Data;

import java.util.List;

@Data
@Builder
public class StockChartResponseDTO {
    public List<StockWithRelatedProductsDto> data;

    @Data
    @Builder
    public static class StockWithRelatedProductsDto {
        public StockDto stock;
        public List<RelatedProductChartDto> relatedProducts;
    }

    @Data
    @Builder
    public static class StockDto {
        public Integer stockId;
        public String ticker;
        public String companyName;
        public List<StockPriceDto> prices;
    }

    @Data
    @Builder
    public static class StockPriceDto {
        public String date;
        public Double open_price;
        public Double close_price;
        public Double low_price;
        public Double high_price;
        public Double change_rate;
        public Long volumn;
    }

    @Data
    @Builder
    public static class RelatedProductChartDto {
        public Integer hscodeId;
        public String hscodeName;
        public String hscode;
        public List<TradeStatDto> kr;
        public List<TradeStatDto> us;
    }

    @Data
    @Builder
    public static class TradeStatDto {
        public String date;
        public long exportValue;
        public long importValue;
    }
}
