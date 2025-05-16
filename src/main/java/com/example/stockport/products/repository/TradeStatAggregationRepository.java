package com.example.stockport.products.repository;

import com.example.stockport.products.entity.TradeStat;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.Repository;

import java.util.List;

public interface TradeStatAggregationRepository extends Repository<TradeStat, Integer> {

    @Query("""
    SELECT ts.year, ts.month,
           SUM(CASE WHEN ts.country = 'KR' THEN ts.importValue ELSE 0 END),
           SUM(CASE WHEN ts.country = 'KR' THEN ts.exportValue ELSE 0 END),
           SUM(CASE WHEN ts.country = 'US' THEN ts.importValue ELSE 0 END),
           SUM(CASE WHEN ts.country = 'US' THEN ts.exportValue ELSE 0 END)
    FROM TradeStat ts
    GROUP BY ts.year, ts.month
    ORDER BY ts.year ASC, ts.month ASC
""")
    List<Object[]> aggregateMonthlyRawStats();

}