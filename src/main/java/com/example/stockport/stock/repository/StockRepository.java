package com.example.stockport.stock.repository;

import com.example.stockport.stock.entity.Stock;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface StockRepository extends JpaRepository<Stock, Integer> {
    List<Stock> findByTickerIn(List<String> tickers);

    List<Stock> findByCompanyNameContainingOrTickerContaining(String keyword, String keyword1);
}
