package com.example.stockport.products.controller;

import com.example.stockport.common.response.ApiResponse;
import com.example.stockport.products.dto.MonthlyTradeStatDto;
import com.example.stockport.products.dto.TradeStatResponse;
import com.example.stockport.products.service.TradeStatAggregationService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/products/trade-stats")
@RequiredArgsConstructor
public class TradeStatAggregationController {

    private final TradeStatAggregationService tradeStatAggregationService;

    @GetMapping("/graph")
    public ApiResponse<TradeStatResponse> getMonthlyTradeStats() {
        TradeStatResponse response = tradeStatAggregationService.getMonthlyTradeStatResponse();
        return ApiResponse.success(HttpStatus.OK, "월별 무역 통계 조회 성공", response);
    }

}