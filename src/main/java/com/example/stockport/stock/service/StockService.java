package com.example.stockport.stock.service;

import com.example.stockport.stock.dto.StockChartResponseDTO;
import com.example.stockport.stock.dto.StockRankResponseDTO;
import com.example.stockport.stock.dto.StockResponseDTO;
import com.example.stockport.stock.dto.StockSearchResponseDTO;

import java.util.List;

public interface StockService {
    StockResponseDTO getStockDetail(Integer stockId);

    StockChartResponseDTO getStockChart(Integer stockId,
//                                        String startDate,
//                                        String endDate,
                                        String type);

    List<StockRankResponseDTO> getTopChangeRateStocks(String code);

    List<StockSearchResponseDTO> searchStocks(String keyword);
}
