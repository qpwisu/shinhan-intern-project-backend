package com.example.stockport.products.service;

import com.example.stockport.graph.repository.StockHsMappingRepository;
import com.example.stockport.products.dto.ProductDetailResponse;
import com.example.stockport.products.dto.ProductSearchResponseDTO;
import com.example.stockport.products.dto.RelatedStockResponse;
import com.example.stockport.products.entity.HsCode;
import com.example.stockport.products.entity.StockHsMapping;
import com.example.stockport.products.repository.HsCodeRepository;
import com.example.stockport.products.repository.TradeStatRepository;
import com.example.stockport.stock.entity.MarketType;
import com.example.stockport.stock.entity.Stock;
import com.example.stockport.stock.entity.StockType;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.redis.core.HashOperations;
import org.springframework.data.redis.core.StringRedisTemplate;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;

// ProductsServiceImplTest.java (Mockito 기반 단위 테스트)
@ExtendWith(MockitoExtension.class)
class ProductsServiceImplTest {

    @InjectMocks
    private ProductsServiceImpl productsService;

    @Mock
    private HsCodeRepository hsCodeRepository;

    @Mock
    private TradeStatRepository tradeStatRepository;

    @Mock
    private StockHsMappingRepository stockHsMappingRepository;

    @Mock
    private StringRedisTemplate redis; // 사용 안 하도록 수정

    @Test
    void getProductDetail_shouldReturnDetail_whenHsCodeExists() {
        HsCode mockHs = HsCode.builder()
                .hsCodeId(263)
                .hsCode("2716")
                .hsName("전기에너지")
                .description("## ⚡ 전기 에너지 (HS 코드: 2716)...")
                .build();

        Mockito.when(hsCodeRepository.findById(2716)).thenReturn(Optional.of(mockHs));

        ProductDetailResponse result = productsService.getProductDetail(2716);

        assertEquals("2716", result.getHsCode());
        assertEquals("전기에너지", result.getHsName());
    }


    @Test
    void getProductDetail_shouldThrow_whenHsCodeNotFound() {
        Mockito.when(hsCodeRepository.findById(99999)).thenReturn(Optional.empty());

        org.junit.jupiter.api.Assertions.assertThrows(
                com.example.stockport.common.error.exception.HsCodeNotFoundException.class,
                () -> productsService.getProductDetail(99999)
        );
    }

}
