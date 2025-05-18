package com.example.stockport.products.controller;

import com.example.stockport.common.response.ApiResponse;
import com.example.stockport.products.dto.*;
import com.example.stockport.products.entity.HsCode;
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
            @RequestParam(defaultValue = "3") int limit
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
    public ApiResponse<List<HsCode>> suggestHs(@RequestParam String keyword) {
        List<HsCode> list = productsService.suggestHs(keyword);

        return ApiResponse.success(HttpStatus.OK, "HS 코드 추천 성공", list);
    }

    /** 품목 + 연관 종목 통합 검색 */
    @GetMapping("/search")
    public ApiResponse<List<ProductSearchResponseDTO>> searchProducts(
            @RequestParam String keyword) {

        List<ProductSearchResponseDTO> items =
                productsService.searchProducts(keyword,null);

        if (items.isEmpty()){
            List<HsCode> list = productsService.suggestHs(keyword);

            items =  productsService.searchProducts(keyword,list);

        }

        return ApiResponse.success(
                HttpStatus.OK, "검색 성공",
                items);
    }

    // ProductsController.java (추가)
    @GetMapping("/trade-rank")
    public ApiResponse<TradeRankResponse> getTradeRank(
                @RequestParam(defaultValue = "KR")  String country,
            @RequestParam(defaultValue = "export") String direction,
            @RequestParam(defaultValue = "10") int limit) {

        TradeRankResponse res = productsService.getTradeRank(
                country.toUpperCase(),
                direction.toLowerCase(),
                limit);

        return ApiResponse.success(HttpStatus.OK, "무역 품목 랭킹 조회 성공", res);
    }
}
