package com.example.stockport.stock.service;

import com.example.stockport.stock.dto.StockChartResponseDTO;
import com.example.stockport.stock.dto.StockRankResponseDTO;
import com.example.stockport.stock.dto.StockResponseDTO;

import java.util.List;

public interface StockService {
    StockResponseDTO getStockDetail(Integer stockId);

    StockChartResponseDTO getStockChart(Integer stockId,
//                                        String startDate,
//                                        String endDate,
                                        String type);

    List<StockRankResponseDTO> getTopVolumeStocks(String code);
}
