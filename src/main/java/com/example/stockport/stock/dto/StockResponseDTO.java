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
public class StockResponseDTO {
    private Map<String, Integer> sentiment;  // ex) {"호재": 30, "악재": 12, "중립": 10}
    private Integer stockId;
    private String currentPrice;
    private String changeRate;
    private String ticker;
    private String companyName;
    private String companyOverview;
    private String marketCap;
    private MarketType marketType;
    private String sector;
    private Float dividendYield;
    private Float eps;
    private String per;
    private String pbr;
    private Float bps;
    private Float saleAccount;
    private StockType stockType;
    private List<RelatedProduct> relatedProducts;

    public static StockResponseDTO from(
            Stock stock,
            String currentPrice,
            String changeRate,
            Map<String, Integer> sentiment,
            List<RelatedProduct> relatedProducts
    ) {
        return StockResponseDTO.builder()
                .sentiment(sentiment)
                .stockId(stock.getStockId())
                .currentPrice(currentPrice)
                .changeRate(changeRate)
                .ticker(stock.getTicker())
                .companyName(stock.getCompanyName())
                .companyOverview(stock.getCompanyOverview())
                .marketCap(stock.getMarketCap())
                .marketType(stock.getMarketType())
                .sector(stock.getSector())
                .dividendYield(stock.getDividendYield())
                .eps(stock.getEps())
                .per(stock.getPer())
                .pbr(stock.getPbr())
                .bps(stock.getBps())
                .saleAccount(stock.getSaleAccount())
                .stockType(stock.getStockType())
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
        private String hscodeDescription;
        private Float corr;
    }
}
