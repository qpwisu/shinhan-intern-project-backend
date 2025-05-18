// backend/src/main/java/com/example/stockport/stock/service/StockServiceImpl.java
package com.example.stockport.stock.service;

import com.example.stockport.common.error.exception.InvalidChartTypeException;
import com.example.stockport.common.error.exception.StockNotFoundException;
import com.example.stockport.common.error.exception.StockRedisDataNotFoundException;
import com.example.stockport.graph.repository.StockHsMappingRepository;
import com.example.stockport.products.entity.HsCode;
import com.example.stockport.products.entity.StockHsMapping;
import com.example.stockport.products.entity.TradeStat;
import com.example.stockport.products.repository.TradeStatRepository;
import com.example.stockport.stock.dto.StockChartResponseDTO;
import com.example.stockport.stock.dto.StockRankResponseDTO;
import com.example.stockport.stock.dto.StockResponseDTO;
import com.example.stockport.stock.dto.StockSearchResponseDTO;
import com.example.stockport.stock.entity.MarketType;
import com.example.stockport.stock.entity.Stock;
import com.example.stockport.stock.entity.StockPriceBase;
import com.example.stockport.stock.repository.*;
import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.annotation.PostConstruct;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.data.redis.core.ZSetOperations;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class StockServiceImpl implements StockService {

        private final StockRepository stockRepository;
        private final StockHsMappingRepository stockHsMappingRepository;
        private final StringRedisTemplate redis;
        private final StockPriceDayRepository stockPriceDayRepository;
        private final StockPriceWeekRepository stockPriceWeekRepository;
        private final StockPriceMonthRepository stockPriceMonthRepository;
        private final StockPriceQuarterRepository stockPriceQuarterRepository;
        private final StockPriceYearRepository stockPriceYearRepository;
        private final TradeStatRepository tradeStatRepository;
        private final ObjectMapper objectMapper = new ObjectMapper();

        private Map<String, PriceFetcher> fetcherMap;

        // 타입별 레포지토리 fetch 함수 맵
        @PostConstruct
        private void initFetcherMap() {
                fetcherMap = Map.of(
                                "day",
                                (id, start, end) -> stockPriceDayRepository.findById_StockIdAndId_DateBetween(id, start,
                                                end),
                                "week",
                                (id, start, end) -> stockPriceWeekRepository.findById_StockIdAndId_DateBetween(id,
                                                start, end),
                                "month",
                                (id, start, end) -> stockPriceMonthRepository.findById_StockIdAndId_DateBetween(id,
                                                start, end),
                                "quarter",
                                (id, start, end) -> stockPriceQuarterRepository.findById_StockIdAndId_DateBetween(id,
                                                start, end),
                                "year", (id, start, end) -> stockPriceYearRepository
                                                .findById_StockIdAndId_DateBetween(id, start, end));
                // fetcherMap = Map.of(
                // "day", (id, start, end) -> stockPriceDayRepository.findById_StockId(id),
                // "week", (id, start, end) -> stockPriceWeekRepository.findById_StockId(id),
                // "month", (id, start, end) -> stockPriceMonthRepository.findById_StockId(id),
                // "quarter", (id, start, end) ->
                // stockPriceQuarterRepository.findById_StockId(id),
                // "year", (id, start, end) -> stockPriceYearRepository.findById_StockId(id)
                // );
        }

        @Override
        public StockResponseDTO getStockDetail(Integer stockId) {
                Stock stock = stockRepository.findById(stockId)
                                .orElseThrow(() -> new StockNotFoundException(stockId));

                List<StockHsMapping> mappings = stockHsMappingRepository.findByStock_StockId(stockId);

                List<StockResponseDTO.RelatedProduct> relatedProducts = mappings.stream()
                                .map(mapping -> {
                                        HsCode hsCode = mapping.getHsCode();
                                        return StockResponseDTO.RelatedProduct.builder()
                                                        .hscodeName(mapping.getHscodeName())
                                                        .relationType(mapping.getRelationType())
                                                        .hscodeId(hsCode.getHsCodeId())
                                                        .hscode(hsCode.getHsCode()) // hs_code 추가
                                                        .hscodeDescription(hsCode.getDescription()) // hs_description 추가
                                                        .corr(mapping.getCorr())
                                                        .build();
                                })
                                .collect(Collectors.toList());

                Map<String, Integer> sentiment = Map.of("호재", 30, "악재", 12, "중립", 10);
                String ticker = stock.getTicker();

                String redisPrefix = isKoreanStock(ticker) ? "kr" : "nasdaq";
                String redisKey = redisPrefix + ":" + ticker;
                String currentPrice = (String) redis.opsForHash().get(redisKey, "currentPrice");
                String changeRate = (String) redis.opsForHash().get(redisKey, "changeRate");

                if (currentPrice == null || changeRate == null) {
                        throw new StockRedisDataNotFoundException(ticker);
                }

                // 더 이상 Float 변환 불필요, 바로 String으로 전달
                return StockResponseDTO.from(stock, currentPrice, changeRate, sentiment, relatedProducts);
        }

        // 간단 예시: 한국 종목 ticker가 숫자면 KR, 아니면 US로 구분
        boolean isKoreanStock(String ticker) {
                return ticker.matches("\\d+");
        }

        @Override
        public StockChartResponseDTO getStockChart(Integer stockId,
                        String startDate,
                        String endDate,
                        String type) {
                Stock stock = stockRepository.findById(stockId).orElse(null);
                if (stock == null)
                        return StockChartResponseDTO.builder().data(List.of()).build();

                PriceFetcher fetcher = fetcherMap.get(type.toLowerCase());
                if (fetcher == null)
                        return StockChartResponseDTO.builder().data(List.of()).build();

                // String startDate = "20210101";
                // String endDate = LocalDate.now().format(DateTimeFormatter.BASIC_ISO_DATE); //
                // yyyyMMdd

                List<? extends StockPriceBase> entities = fetcher.fetch(stockId, startDate, endDate);
                List<StockChartResponseDTO.StockPriceDto> prices = entities.stream()
                                .map(this::toDto)
                                .collect(Collectors.toList());
                System.out.println("prices = " + prices);

                // 연관 품목 및 무역 통계 조회
                List<StockHsMapping> mappings = stockHsMappingRepository.findByStock_StockId(stockId);

                List<StockChartResponseDTO.RelatedProductChartDto> relatedProducts = mappings.stream()
                                .map(mapping -> {
                                        HsCode hsCode = mapping.getHsCode();
                                        // 무역 통계 데이터 조회 (KR, US)
                                        List<TradeStat> krStats = tradeStatRepository
                                                        .findByHsCodeIdAndCountry(hsCode.getHsCodeId(), "KR");
                                        List<TradeStat> usStats = tradeStatRepository
                                                        .findByHsCodeIdAndCountry(hsCode.getHsCodeId(), "US");

                                        List<StockChartResponseDTO.TradeStatDto> kr = krStats.stream()
                                                        .map(stat -> StockChartResponseDTO.TradeStatDto.builder()
                                                                        .date(stat.getYear() + String.format("%02d",
                                                                                        stat.getMonth()))
                                                                        .exportValue(stat.getExportValue())
                                                                        .importValue(stat.getImportValue())
                                                                        .build())
                                                        .toList();

                                        List<StockChartResponseDTO.TradeStatDto> us = usStats.stream()
                                                        .map(stat -> StockChartResponseDTO.TradeStatDto.builder()
                                                                        .date(stat.getYear() + String.format("%02d",
                                                                                        stat.getMonth()))
                                                                        .exportValue(stat.getExportValue())
                                                                        .importValue(stat.getImportValue())
                                                                        .build())
                                                        .toList();

                                        return StockChartResponseDTO.RelatedProductChartDto.builder()
                                                        .hscodeId(hsCode.getHsCodeId())
                                                        .hscodeName(hsCode.getHsName())
                                                        .hscode(hsCode.getHsCode())
                                                        .kr(kr)
                                                        .us(us)
                                                        .build();
                                })
                                .collect(Collectors.toList());

                StockChartResponseDTO.StockDto stockDto = StockChartResponseDTO.StockDto.builder()
                                .stockId(stock.getStockId())
                                .ticker(stock.getTicker())
                                .companyName(stock.getCompanyName())
                                .prices(prices)
                                .build();

                StockChartResponseDTO.StockWithRelatedProductsDto stockWithRelated = StockChartResponseDTO.StockWithRelatedProductsDto
                                .builder()
                                .stock(stockDto)
                                .relatedProducts(relatedProducts)
                                .build();

                StockChartResponseDTO response = StockChartResponseDTO.builder()
                                .data(List.of(stockWithRelated))
                                .build();
                return response;

        }

        @Override
        public List<StockRankResponseDTO> getTopChangeRateStocks(String code) {
                String redisPrefix = switch (code.toUpperCase()) {
                        case "KR" -> "kr";
                        case "US" -> "nasdaq";
                        default -> throw new InvalidChartTypeException(code);
                };
                MarketType marketType = switch (code.toUpperCase()) {
                        case "KR" -> MarketType.KOSPI;
                        case "US" -> MarketType.NASDAQ;
                        default -> throw new InvalidChartTypeException(code);
                };
                String zsetKey = redisPrefix + ":top_change_rate";
                ZSetOperations<String, String> zSetOps = redis.opsForZSet();
                // 등락률 상위 20개 ticker
                Set<String> tickers = zSetOps.reverseRange(zsetKey, 0, 19);
                if (tickers == null || tickers.isEmpty())
                        return List.of();

                // DB에서 ticker로 종목 정보 조회 (한 번에)
                List<Stock> stocks = stockRepository.findByTickerIn(new ArrayList<>(tickers));

                if (stocks == null)
                        return List.of();

                Map<String, Stock> tickerToStock = new HashMap<>();
                for (Stock s : stocks)
                        tickerToStock.put(s.getTicker(), s);

                List<StockRankResponseDTO> result = new ArrayList<>();
                for (String ticker : tickers) {
                        String hashKey = redisPrefix + ":" + ticker;
                        Map<Object, Object> redisMap = redis.opsForHash().entries(hashKey);
                        if (redisMap.isEmpty())
                                continue;
                        Stock stock = tickerToStock.get(ticker);
                        if (stock == null)
                                continue;
                        result.add(StockRankResponseDTO.builder()
                                        .stockId(stock.getStockId())
                                        .ticker(ticker)
                                        .companyName(stock.getCompanyName())
                                        .currentPrice(toPlainString(redisMap.get("currentPrice")))
                                        .changeRate(toPlainString(redisMap.get("changeRate")))
                                        .volume(toPlainString(redisMap.get("volume")))
                                        .marketType(marketType)
                                        .build());
                        if (result.size() == 20)
                                break; // 결과가 10개가 되면 중단
                }
                return result;
        }

        @Override
        public List<StockSearchResponseDTO> searchStocks(String keyword) {
                // 종목명 또는 티커에 keyword가 포함된 종목 조회
                List<Stock> stocks = stockRepository.findByCompanyNameOrTickerWithMappings(keyword,
                                PageRequest.of(0, 5));

                if (stocks == null || stocks.isEmpty())
                        return List.of();

                List<StockSearchResponseDTO> result = new ArrayList<>();
                for (Stock stock : stocks) {
                        List<StockSearchResponseDTO.RelatedProduct> relatedProducts = stock.getStockHsMappings()
                                        .stream()
                                        .map(mapping -> {
                                                HsCode hsCode = mapping.getHsCode();
                                                return StockSearchResponseDTO.RelatedProduct.builder()
                                                                .hscodeName(hsCode.getHsName())
                                                                .relationType(mapping.getRelationType())
                                                                .hscodeId(hsCode.getHsCodeId())
                                                                .hscode(hsCode.getHsCode())
                                                                .build();
                                        })
                                        .collect(Collectors.toList());

                        String ticker = stock.getTicker();

                        String redisPrefix = isKoreanStock(ticker) ? "kr" : "nasdaq";
                        String redisKey = redisPrefix + ":" + ticker;
                        String currentPrice = (String) redis.opsForHash().get(redisKey, "currentPrice");
                        String changeRate = (String) redis.opsForHash().get(redisKey, "changeRate");

                        result.add(StockSearchResponseDTO.builder()
                                        .stockId(stock.getStockId())
                                        .currentPrice(currentPrice)
                                        .changeRate(changeRate)
                                        .ticker(stock.getTicker())
                                        .companyName(stock.getCompanyName())
                                        .relatedProducts(relatedProducts)
                                        .marketType(stock.getMarketType())
                                        .build());
                }
                return result;
        }

        String toPlainString(Object obj) {
                if (obj == null)
                        return null;
                try {
                        return new java.math.BigDecimal(obj.toString()).toPlainString();
                } catch (Exception e) {
                        return obj.toString();
                }
        }

        private StockChartResponseDTO.StockPriceDto toDto(StockPriceBase entity) {
                Double changeRate = entity.getChangeRate() != null ? entity.getChangeRate().doubleValue() : 0.0;

                return StockChartResponseDTO.StockPriceDto.builder()
                                .date(entity.getId().getDate())
                                .open_price(entity.getOpenPrice().doubleValue())
                                .close_price(entity.getClosePrice().doubleValue())
                                .low_price(entity.getLowPrice().doubleValue())
                                .high_price(entity.getHighPrice().doubleValue())
                                .change_rate(changeRate)
                                .volumn(entity.getVolumn())
                                .build();
        }

        @FunctionalInterface
        interface PriceFetcher {
                List<? extends StockPriceBase> fetch(Integer stockId, String startDate, String endDate);
        }
}