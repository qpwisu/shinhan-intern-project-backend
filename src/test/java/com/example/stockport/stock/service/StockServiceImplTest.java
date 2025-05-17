package com.example.stockport.stock.service;

import com.example.stockport.graph.repository.StockHsMappingRepository;
import com.example.stockport.products.entity.HsCode;
import com.example.stockport.products.entity.StockHsMapping;
import com.example.stockport.stock.dto.StockResponseDTO;
import com.example.stockport.stock.entity.MarketType;
import com.example.stockport.stock.entity.Stock;
import com.example.stockport.stock.entity.StockType;
import com.example.stockport.stock.repository.StockRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Map;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;

@ExtendWith(MockitoExtension.class)
class StockServiceImplTest {

    @InjectMocks
    private StockServiceImpl stockService;

    @Mock private StockRepository stockRepository;
    @Mock private StockHsMappingRepository stockHsMappingRepository;

    @Test
    void getStockDetail_shouldReturnDetail_whenStockExists() {
        // given
        Stock stock = Stock.builder()
                .stockId(6)
                .ticker("267250")
                .companyName("HD현대")
                .companyOverview("동사는 2017년 HD한국조선해양의 인적분할로 출범한 지주회사...")
                .marketType(MarketType.KOSPI)
                .build();

        HsCode hsCode = HsCode.builder()
                .hsCodeId(61536)
                .hsCode("2710")
                .hsName("석유와가스")
                .description("석유화학 및 가스 산업 관련 품목")
                .build();

        StockHsMapping mapping = StockHsMapping.builder()
                .hsCode(hsCode)
                .stock(stock)
                .relationType(StockType.EXPORT)
                .hscodeName("석유와가스")
                .build();

        Mockito.when(stockRepository.findById(6)).thenReturn(Optional.of(stock));
        Mockito.when(stockHsMappingRepository.findByStock_StockId(6)).thenReturn(List.of(mapping));

        // 임의값 수동 생성
        String currentPrice = "179.96";
        String changeRate = "+6.36%";
        Map<String, Integer> sentiment = Map.of("호재", 30, "악재", 12, "중립", 10);

        // 수동 주입된 expected 결과와 비교
        StockResponseDTO expected = StockResponseDTO.from(stock, currentPrice, changeRate, sentiment, List.of(
                StockResponseDTO.RelatedProduct.builder()
                        .hscodeId(hsCode.getHsCodeId())
                        .hscode(hsCode.getHsCode())
                        .hscodeName(hsCode.getHsName())
                        .hscodeDescription(hsCode.getDescription())
                        .relationType(StockType.EXPORT)
                        .build()
        ));

        // 직접 stockService 내부 Redis 관련 코드는 주석 처리된 상태여야 함
        var actual = stockService.getStockDetail(6);

        assertEquals(expected.getTicker(), actual.getTicker());
        assertEquals(expected.getCompanyName(), actual.getCompanyName());
        assertEquals(expected.getCurrentPrice(), actual.getCurrentPrice());
        assertEquals(expected.getChangeRate(), actual.getChangeRate());
        assertEquals(expected.getRelatedProducts().get(0).getHscodeName(), actual.getRelatedProducts().get(0).getHscodeName());
    }

    @Test
    void getStockDetail_shouldThrowException_whenStockNotFound() {
        // given
        Integer nonexistentStockId = 99999999;
        Mockito.when(stockRepository.findById(nonexistentStockId)).thenReturn(Optional.empty());

        // when & then
        org.junit.jupiter.api.Assertions.assertThrows(
                com.example.stockport.common.error.exception.StockNotFoundException.class,
                () -> stockService.getStockDetail(nonexistentStockId)
        );
    }

}

