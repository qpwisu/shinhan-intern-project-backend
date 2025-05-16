package com.example.stockport.products.controller;

import com.example.stockport.common.response.ApiResponse;
import com.example.stockport.products.dto.*;
import com.example.stockport.products.service.ProductsService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/products")
public class ProductsController {

    private final ProductsService productsService;

    /** 품목 기본 정보 조회 */
    @GetMapping("/{hscodeId}")
    public ApiResponse<ProductDetailResponse> getProductDetail(@PathVariable Integer hscodeId) {
        ProductDetailResponse response = productsService.getProductDetail(hscodeId);
        return ApiResponse.success(HttpStatus.OK, "조회 성공", response);
    }

    /** 관련 종목 조회 (국내/미국) */
    @GetMapping("/{hscodeId}/related-stocks")
    public ApiResponse<RelatedStockResponse> getRelatedStocks(
            @PathVariable Integer hscodeId,
            @RequestParam(defaultValue = "6") int limit
    ) {
        RelatedStockResponse response = productsService.getRelatedStocks(hscodeId, limit);
        return ApiResponse.success(HttpStatus.OK, "연관 종목 조회 성공", response);
    }

    /** 무역 통계 조회 */
    @GetMapping("/{hscodeId}/trade-stats")
    public ApiResponse<TradeStatResponse> getTradeStats(@PathVariable Integer hscodeId) {
        TradeStatResponse response = productsService.getTradeStats(hscodeId);
        return ApiResponse.success(HttpStatus.OK, "무역 통계 조회 성공", response);
    }

    @GetMapping("/hs-suggestions")
    public ApiResponse<List<HsSuggestion>> suggestHs(@RequestParam String keyword) {
        List<HsSuggestion> list = productsService.suggestHs(keyword);
        return ApiResponse.success(HttpStatus.OK, "HS 코드 추천 성공", list);
    }
}
