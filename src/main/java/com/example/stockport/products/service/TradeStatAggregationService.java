package com.example.stockport.products.service;

import com.example.stockport.products.dto.MonthlyTradeStatDto;
import com.example.stockport.products.dto.TradeStatResponse;

import java.util.List;

public interface TradeStatAggregationService {
    TradeStatResponse getMonthlyTradeStatResponse();

}
