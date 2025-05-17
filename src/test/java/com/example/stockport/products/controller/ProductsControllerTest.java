package com.example.stockport.products.controller;

import com.example.stockport.common.error.exception.HsCodeNotFoundException;
import com.example.stockport.products.dto.ProductDetailResponse;
import com.example.stockport.products.service.ProductsService;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Import;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.test.web.servlet.MockMvc;

import java.util.Map;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
@Import(ProductsControllerTest.MockServiceConfig.class)
class ProductsControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ProductsService productsService;

    @TestConfiguration
    static class MockServiceConfig {
        @Bean
        public ProductsService productsService() {
            return Mockito.mock(ProductsService.class);
        }
    }

    //품목 정상 조회 테스트
    @Test
    void testGetProductDetail_success() throws Exception {
        ProductDetailResponse mockResponse = ProductDetailResponse.builder()
                .hsCode("8542")
                .hsName("반도체")
                .description("전자기기 구성품")
                .sentiment(Map.of("호재", 30, "악재", 10))
                .build();

        Mockito.when(productsService.getProductDetail(1)).thenReturn(mockResponse);

        mockMvc.perform(get("/api/products/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.hsCode").value("8542"))
                .andExpect(jsonPath("$.data.hsName").value("반도체"));
    }

    //품목이 존재하지 않는 ID일 때 예외 응답 테스트
    @Test
    void testGetProductDetail_notFound() throws Exception {
        Mockito.when(productsService.getProductDetail(99999))
                .thenThrow(new HsCodeNotFoundException(99999));

        mockMvc.perform(get("/api/products/99999"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.message").value("해당 품목(99999)을 찾을 수 없습니다"));
    }
}
