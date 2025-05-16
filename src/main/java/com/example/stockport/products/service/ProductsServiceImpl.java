package com.example.stockport.products.service;

import com.example.stockport.graph.repository.StockHsMappingRepository;
import com.example.stockport.products.dto.HsSuggestion;
import com.example.stockport.products.dto.ProductDetailResponse;
import com.example.stockport.products.dto.RelatedStockResponse;
import com.example.stockport.products.dto.TradeStatResponse;
import com.example.stockport.products.entity.HsCode;
import com.example.stockport.products.entity.StockHsMapping;
import com.example.stockport.products.entity.TradeStat;
import com.example.stockport.products.repository.HsCodeRepository;
import com.example.stockport.products.repository.TradeStatRepository;
import com.example.stockport.stock.entity.MarketType;
import com.example.stockport.stock.entity.Stock;
import lombok.RequiredArgsConstructor;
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
    private final RestTemplate restTemplate = new RestTemplate();   // ← 추가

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
                    .name(mapping.getHscodeName())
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
}