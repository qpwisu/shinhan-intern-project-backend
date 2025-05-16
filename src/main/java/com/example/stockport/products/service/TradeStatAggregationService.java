package com.example.stockport.products.service;

import com.example.stockport.products.dto.MonthlyTradeStatDto;

import java.util.List;

public interface TradeStatAggregationService {
    List<MonthlyTradeStatDto> getMonthlyTradeStats();
}
