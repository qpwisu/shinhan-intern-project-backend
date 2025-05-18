package com.example.stockport.stock.controller;

import com.example.stockport.common.response.ApiResponse;
import com.example.stockport.stock.dto.StockChartResponseDTO;
import com.example.stockport.stock.dto.StockRankResponseDTO;
import com.example.stockport.stock.dto.StockResponseDTO;
import com.example.stockport.stock.dto.StockSearchResponseDTO;
import com.example.stockport.stock.service.StockService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/stocks")
public class StockController {

    private final StockService stockService;

    /**
     * 개별 종목 조회
     */
    @GetMapping("/{stockId}")
    public ApiResponse<StockResponseDTO> getStockDetail(@PathVariable("stockId") Integer stockId) {
        StockResponseDTO response = stockService.getStockDetail(stockId);
        return ApiResponse.success(HttpStatus.OK, "개별 종목 조회 성공", response);
    }

    /**
     * 종목 검색
     */
    @GetMapping("/search")
    public ApiResponse<List<StockSearchResponseDTO>> searchStocks(@RequestParam String keyword) {
        List<StockSearchResponseDTO> data = stockService.searchStocks(keyword);
        return ApiResponse.success(HttpStatus.OK, "종목 검색 조회 성공", data);
    }

    /**
     * 개별 종목 주가 차트 조회
     */
    @GetMapping("/charts/{stockId}")
    public ApiResponse<StockChartResponseDTO> getStockChart(
            @PathVariable("stockId") Integer stockId,
//            @RequestParam String startDate,
//            @RequestParam String endDate,
            @RequestParam String type
    ) {
        StockChartResponseDTO response = stockService.getStockChart(stockId,
//                startDate,
//                endDate,
                type);
        return ApiResponse.success(HttpStatus.OK, "개별 종목 주가 차트 조회 성공", response);
    }

    /**
     * 거래량 상위 10 종목 조회
     */
    @GetMapping("/rank")
    public ApiResponse<List<StockRankResponseDTO>> getStockRank(@RequestParam String code) {
        List<StockRankResponseDTO> data = stockService.getTopChangeRateStocks(code);
        return ApiResponse.success(HttpStatus.OK, "거래량 상위 TOP 10 조회 성공", data);
    }
}