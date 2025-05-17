package com.example.stockport.products.service;

import com.example.stockport.products.dto.TradeStatResponse;
import com.example.stockport.products.repository.TradeStatAggregationRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class TradeStatAggregationServiceImpl implements TradeStatAggregationService {

    private final TradeStatAggregationRepository repository;

    @Override
    public TradeStatResponse getMonthlyTradeStatResponse() {
        List<Object[]> raw = repository.aggregateMonthlyRawStats();

        List<TradeStatResponse.TradeData> kr = raw.stream()
                .map(r -> TradeStatResponse.TradeData.builder()
                        .date(((Integer) r[0]) + String.format("%02d", (Integer) r[1])) // "202401"
                        .exportValue((Long) r[3]) // krExport
                        .importValue((Long) r[2]) // krImport
                        .build())
                .toList();

        List<TradeStatResponse.TradeData> us = raw.stream()
                .map(r -> TradeStatResponse.TradeData.builder()
                        .date(((Integer) r[0]) + String.format("%02d", (Integer) r[1])) // "202401"
                        .exportValue((Long) r[5]) // usExport
                        .importValue((Long) r[4]) // usImport
                        .build())
                .toList();

        return TradeStatResponse.builder()
                .kr(kr)
                .us(us)
                .build();
    }


}