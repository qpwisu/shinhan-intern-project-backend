package com.example.stockport.stock.repository;

import com.example.stockport.stock.entity.*;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface StockPriceWeekRepository extends JpaRepository<StockPriceWeek, StockPriceId> {
    List<StockPriceWeek> findById_StockIdAndId_DateBetween(Integer stockId, String start, String end);
    List<StockPriceWeek> findById_StockId(Integer stockId);
}
