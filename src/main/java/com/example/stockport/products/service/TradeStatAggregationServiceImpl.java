package com.example.stockport.products.service;


import com.example.stockport.products.dto.MonthlyTradeStatDto;
import com.example.stockport.products.repository.TradeStatAggregationRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class TradeStatAggregationServiceImpl implements TradeStatAggregationService {

    private final TradeStatAggregationRepository repository;

    @Override
    public List<MonthlyTradeStatDto> getMonthlyTradeStats() {
        List<Object[]> raw = repository.aggregateMonthlyRawStats();

        return raw.stream().map(r -> {
            int year = (Integer) r[0];
            int month = (Integer) r[1];
            String monthStr = String.format("%04d-%02d", year, month);

            return MonthlyTradeStatDto.builder()
                    .month(monthStr)
                    .krImport((Long) r[2])
                    .krExport((Long) r[3])
                    .usImport((Long) r[4])
                    .usExport((Long) r[5])
                    .build();
        }).toList();
    }

}