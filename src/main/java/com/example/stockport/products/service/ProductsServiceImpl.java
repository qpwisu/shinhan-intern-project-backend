package com.example.stockport.products.service;

import com.example.stockport.common.error.exception.HsCodeNotFoundException;
import com.example.stockport.common.error.exception.RelatedStockNotFoundException;
import com.example.stockport.common.error.exception.TradeRankNotFoundException;
import com.example.stockport.common.error.exception.TradeStatNotFoundException;
import com.example.stockport.graph.repository.StockHsMappingRepository;
import com.example.stockport.products.dto.*;
import com.example.stockport.products.entity.HsCode;
import com.example.stockport.products.entity.StockHsMapping;
import com.example.stockport.products.entity.TradeStat;
import com.example.stockport.products.repository.HsCodeRepository;
import com.example.stockport.products.repository.TradeStatRepository;
import com.example.stockport.stock.entity.MarketType;
import com.example.stockport.stock.entity.Stock;
import lombok.RequiredArgsConstructor;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;
import org.jsoup.Jsoup;
import org.jsoup.nodes.Document;
import org.jsoup.nodes.Element;
import org.springframework.http.*;
import org.springframework.util.LinkedMultiValueMap;
import org.springframework.util.MultiValueMap;

import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.time.YearMonth;
import java.util.*;
import java.util.stream.Collectors;
import java.util.stream.IntStream;

@Service
@RequiredArgsConstructor
public class ProductsServiceImpl implements ProductsService {
    private final StringRedisTemplate redis;
    private final HsCodeRepository hsCodeRepository;
    private final StockHsMappingRepository stockHsMappingRepository;
    private final TradeStatRepository tradeStatRepository;
    private final RestTemplate restTemplate = new RestTemplate();   // ← 추가

    @Override
    public ProductDetailResponse getProductDetail(Integer hscodeId) {
        HsCode hsCode = hsCodeRepository.findById(hscodeId)
                .orElseThrow(() -> new HsCodeNotFoundException(hscodeId));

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

        if (mappings == null || mappings.isEmpty()) {
            return RelatedStockResponse.builder().kr(List.of()).us(List.of()).build();
        }

        List<RelatedStockResponse.StockInfo> kr = mappings.stream()
            .filter(m -> MarketType.KOSPI.equals(m.getStock().getMarketType()) || MarketType.KOSDAQ.equals(m.getStock().getMarketType()))
            .sorted(Comparator.comparing(StockHsMapping::getCorr, Comparator.nullsLast(Comparator.reverseOrder())))
            .limit(limit)
            .map(m -> {
                Stock stock = m.getStock();
                return RelatedStockResponse.StockInfo.builder()
                        .stockId(stock.getStockId())
                        .ticker(stock.getTicker())
                        .name(stock.getCompanyName())
                        .corr(m.getCorr())
                        .companyOverview(stock.getCompanyOverview())
                        .build();
            }).toList();

        List<RelatedStockResponse.StockInfo> us = mappings.stream()
            .filter(m -> MarketType.NASDAQ.equals(m.getStock().getMarketType()))
            .sorted(Comparator.comparing(StockHsMapping::getCorr, Comparator.nullsLast(Comparator.reverseOrder())))
            .limit(limit)
            .map(m -> {
                Stock stock = m.getStock();
                return RelatedStockResponse.StockInfo.builder()
                        .stockId(stock.getStockId())
                        .ticker(stock.getTicker())
                        .name(m.getHscodeName())
                        .corr(m.getCorr())
                        .companyOverview(stock.getCompanyOverview())
                        .build();
            }).toList();

        return RelatedStockResponse.builder()
                .kr(kr)
                .us(us)
                .build();
    }

    @Override
    public TradeStatResponse getTradeStats(Integer hscodeId) {
        List<TradeStat> krStats = tradeStatRepository.findByHsCodeIdAndCountry(hscodeId, "KR");
        List<TradeStat> usStats = tradeStatRepository.findByHsCodeIdAndCountry(hscodeId, "US");

        List<TradeStatResponse.TradeData> kr = (krStats != null) ? krStats.stream()
                .map(stat -> TradeStatResponse.TradeData.builder()
                        .date(stat.getYear() + String.format("%02d", stat.getMonth()))
                        .exportValue(stat.getExportValue())
                        .importValue(stat.getImportValue())
                        .build())
                .toList() : Collections.emptyList();

        List<TradeStatResponse.TradeData> us = (usStats != null) ? usStats.stream()
                .map(stat -> TradeStatResponse.TradeData.builder()
                        .date(stat.getYear() + String.format("%02d", stat.getMonth()))
                        .exportValue(stat.getExportValue())
                        .importValue(stat.getImportValue())
                        .build())
                .toList() : Collections.emptyList();

        return TradeStatResponse.builder()
                .kr(kr)
                .us(us)
                .build();
    }

    @Override
    public List<HsSuggestion> suggestHs(String keywordKo) {

        // 1) form-urlencoded POST 바디
        MultiValueMap<String, String> body = new LinkedMultiValueMap<>();
        String keywordEn = "semiconductor"; // 예시
        String wheres = "sh_type=KoE|sh_name=" + keywordKo +
                "|sh_name2=" + keywordEn + "|hsCode=|";
        body.add("wheres", wheres);

        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_FORM_URLENCODED);
        HttpEntity<MultiValueMap<String, String>> entity = new HttpEntity<>(body, headers);

        // 2) POST 호출
        ResponseEntity<String> res = restTemplate.postForEntity(
                "https://www.hs-tariff.com/main/hs_mti_ai_main/ai/index.data1.php",
                entity,
                String.class);

        if (!res.getStatusCode().is2xxSuccessful() || res.getBody() == null) {
            return List.of();
        }

        // 3) Jsoup 파싱
        Document doc = Jsoup.parse(res.getBody());
        List<HsSuggestion> list = new ArrayList<>();
        for (Element li : doc.select("ul#data_table li")) {
            Element codeEl = li.selectFirst("i.f_blue");
            Element descEl = li.selectFirst("span.hs4_name");
            if (codeEl != null && descEl != null) {

                String hsCodeStr = codeEl.text().trim();           // "8486"

                // ── DB에서 hsCodeId 조회 ──
                Integer hsId = hsCodeRepository.findByHsCode(hsCodeStr)
                        .map(HsCode::getHsCodeId)          // PK
                        .orElse(null);                     // 없으면 null

                list.add(new HsSuggestion(
                        hsId,              // ← 실제 PK (or null)
                        hsCodeStr,         // 4자리 코드
                        descEl.text().trim()));
            }
        }
        return list;
    }

    @Override
    public List<ProductSearchResponseDTO> searchProducts(String keyword) {

        /* ① 키워드로 HS 한 번만 검색 */
        List<HsCode> hsList = hsCodeRepository
                .findTop5ByHsNameContainingOrHsCodeContaining(keyword, keyword);
        if (hsList.isEmpty()) return List.of(); // 빈 배열 반환

        /* ② 매핑·종목을 한 방에 가져온 뒤 메모리에서 그룹핑 */
        List<Integer> hsIds = hsList.stream()
                .map(HsCode::getHsCodeId)
                .toList();
        List<StockHsMapping> mappingList =
                stockHsMappingRepository.findAllByHsIdsFetchStock(hsIds);
        if (mappingList.isEmpty()) return List.of(); // 빈 배열 반환

        Map<Integer, List<StockHsMapping>> mapByHs =
                mappingList.stream()
                        .collect(Collectors.groupingBy(m -> m.getHsCode().getHsCodeId()));

        /* ③ Redis 멀티 GET으로 주가·등락률 일괄 조회 */
        List<String> allTickers = mapByHs.values().stream()
                .flatMap(List::stream)
                .map(m -> m.getStock().getTicker())
                .distinct()
                .toList();

        List<String> redisKeys = allTickers.stream()
                .map(t -> (isKoreanStock(t) ? "kr:" : "nasdaq:") + t)
                .toList();
        Map<String, String> priceMap  = new HashMap<>();
        Map<String, String> changeMap = new HashMap<>();

        for (String redisKey : redisKeys) {
            List<Object> vals = redis.opsForHash()
                    .multiGet(redisKey, List.of("currentPrice", "changeRate"));
            String ticker = redisKey.substring(redisKey.indexOf(':') + 1);
            priceMap.put(ticker, vals.get(0) != null ? vals.get(0).toString() : null);
            changeMap.put(ticker, vals.get(1) != null ? vals.get(1).toString() : null);
        }

        /* ④ 결과 DTO 빌드 */
        List<ProductSearchResponseDTO> result = new ArrayList<>();

        for (HsCode hs : hsList) {
            List<StockHsMapping> mappings = mapByHs.getOrDefault(hs.getHsCodeId(), List.of());

            List<ProductSearchResponseDTO.RelatedStock> related = mappings.stream()
                    .sorted(Comparator.comparing(StockHsMapping::getCorr, Comparator.nullsLast(Comparator.reverseOrder())))
                    .limit(3)
                    .map(m -> {
                        Stock s = m.getStock();
                        String tkr = s.getTicker();
                        return ProductSearchResponseDTO.RelatedStock.builder()
                                .stockId(s.getStockId())
                                .ticker(tkr)
                                .companyName(s.getCompanyName())
                                .currentPrice(priceMap.get(tkr))
                                .changeRate(changeMap.get(tkr))
                                .relationType(m.getRelationType())
                                .marketType(s.getMarketType())
                                .build();
                    }).toList();

            result.add(ProductSearchResponseDTO.builder()
                    .hsCodeId(hs.getHsCodeId())
                    .hsCode(hs.getHsCode())
                    .hsName(hs.getHsName())
                    .relatedStocks(related)
                    .build());
        }
        return result;
    }



    private boolean isKoreanStock(String ticker) {
        return ticker.matches("\\d+");
    }

    @Override
    public TradeRankResponse getTradeRank(String country, String direction, int limit) {

        int fromYm = YearMonth.now().minusMonths(12).getYear() * 100
                + YearMonth.now().minusMonths(12).getMonthValue();

        List<Map<String, Object>> rows =
                tradeStatRepository.findRankedHs(country, direction, fromYm, limit);

        List<TradeRankResponse.Item> list = (rows != null && !rows.isEmpty())
                ? rows.stream()
                .map(r -> TradeRankResponse.Item.builder()
                        .hsCodeId(((Number) r.get("hsCodeId")).intValue())
                        .hsCode((String) r.get("hsCode"))
                        .hsName((String) r.get("hsName"))
                        .exportValue(((Number) r.get("exportTotal")).longValue())
                        .importValue(((Number) r.get("importTotal")).longValue())
                        .build())
                .toList()
                : List.of(); // ← 빈 배열 반환

        return TradeRankResponse.builder()
                .country(country)
                .direction(direction)
                .limit(limit)
                .items(list)
                .build();
    }

}