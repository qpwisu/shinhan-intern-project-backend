package com.example.stockport.products.service;

import com.example.stockport.products.dto.ProductDetailResponse;
import com.example.stockport.products.dto.RelatedStockResponse;
import com.example.stockport.products.dto.TradeStatResponse;
import com.example.stockport.products.entity.HsCode;
import com.example.stockport.products.entity.StockHsMapping;
import com.example.stockport.products.entity.TradeStat;
import com.example.stockport.products.repository.HsCodeRepository;
import com.example.stockport.products.repository.StockHsMappingRepository;
import com.example.stockport.products.repository.TradeStatRepository;
import com.example.stockport.stock.entity.MarketType;
import com.example.stockport.stock.entity.Stock;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.NoSuchElementException;

@Service
@RequiredArgsConstructor
public class ProductsServiceImpl implements ProductsService {

    private final HsCodeRepository hsCodeRepository;
    private final StockHsMappingRepository stockHsMappingRepository;
    private final TradeStatRepository tradeStatRepository;

    @Override
    public ProductDetailResponse getProductDetail(Integer hscodeId) {
        HsCode hsCode = hsCodeRepository.findById(hscodeId)
                .orElseThrow(() -> new NoSuchElementException("존재하지 않는 HS코드입니다."));

        return ProductDetailResponse.builder()
                .hsCode(hsCode.getHsCode())
                .hsName(hsCode.getHsName())
                .description(hsCode.getDescription())
                .sentiment(Map.of("호재", 30, "악재", 12, "중립", 10)) // TODO: 뉴스 분석 연동 가능
                .build();
    }

    @Override
    public RelatedStockResponse getRelatedStocks(Integer hsCodeId, int limit) {
        List<StockHsMapping> mappings = stockHsMappingRepository.findByHsCode_HsCodeIdFetchStock(hsCodeId);

        List<RelatedStockResponse.StockInfo> kr = new ArrayList<>();
        List<RelatedStockResponse.StockInfo> us = new ArrayList<>();

        for (StockHsMapping mapping : mappings) {
            Stock stock = mapping.getStock(); // 이제 null 아님
            RelatedStockResponse.StockInfo dto = RelatedStockResponse.StockInfo.builder()
                    .stockId(stock.getStockId())
                    .ticker(stock.getTicker())
                    .name(stock.getCompanyName())
                    .companyOverview(stock.getCompanyOverview())
                    .build();


            if (MarketType.KOSPI.equals(stock.getMarketType()) || MarketType.KOSDAQ.equals(stock.getMarketType())) {
                kr.add(dto);
            } else if (MarketType.NASDAQ.equals(stock.getMarketType())) {
                us.add(dto);
            }
        }

        return RelatedStockResponse.builder()
                .kr(kr.stream().limit(limit).toList())
                .us(us.stream().limit(limit).toList())
                .build();
    }

    @Override
    public TradeStatResponse getTradeStats(Integer hscodeId) {
        List<TradeStat> krStats = tradeStatRepository.findByHsCodeIdAndCountry(hscodeId, "KR");
        List<TradeStat> usStats = tradeStatRepository.findByHsCodeIdAndCountry(hscodeId, "US");

        List<TradeStatResponse.TradeData> kr = krStats.stream()
                .map(stat -> TradeStatResponse.TradeData.builder()
                        .date(stat.getYear() + String.format("%02d", stat.getMonth()))
                        .exportValue(stat.getExportValue())
                        .importValue(stat.getImportValue())
                        .build())
                .toList();

        List<TradeStatResponse.TradeData> us = usStats.stream()
                .map(stat -> TradeStatResponse.TradeData.builder()
                        .date(stat.getYear() + String.format("%02d", stat.getMonth()))
                        .exportValue(stat.getExportValue())
                        .importValue(stat.getImportValue())
                        .build())
                .toList();

        return TradeStatResponse.builder()
                .kr(kr)
                .us(us)
                .build();
    }
}