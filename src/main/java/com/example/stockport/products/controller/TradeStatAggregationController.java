package com.example.stockport.products.controller;

import com.example.stockport.common.response.ApiResponse;
import com.example.stockport.products.dto.MonthlyTradeStatDto;
import com.example.stockport.products.service.TradeStatAggregationService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/trade-stats")
@RequiredArgsConstructor
public class TradeStatAggregationController {

    private final TradeStatAggregationService tradeStatAggregationService;

    @GetMapping("/graph")
    public ApiResponse<List<MonthlyTradeStatDto>> getMonthlyTradeStats() {
        List<MonthlyTradeStatDto> result = tradeStatAggregationService.getMonthlyTradeStats();
        return ApiResponse.success(HttpStatus.OK, "월별 무역 통계 조회 성공", result);
    }
}