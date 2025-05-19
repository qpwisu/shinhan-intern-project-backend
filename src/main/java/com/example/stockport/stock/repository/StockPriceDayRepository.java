package com.example.stockport.stock.repository;

import com.example.stockport.stock.entity.StockPriceDay;
import com.example.stockport.stock.entity.StockPriceId;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface StockPriceDayRepository extends JpaRepository<StockPriceDay, StockPriceId> {
    List<StockPriceDay> findById_StockIdAndId_DateBetween(Integer stockId, String start, String end);
    List<StockPriceDay> findById_StockId(Integer stockId);
}
