package com.example.stockport.stock.repository;

import com.example.stockport.stock.entity.StockPriceBase;
import com.example.stockport.stock.entity.StockPriceId;
import com.example.stockport.stock.entity.StockPriceWeek;
import com.example.stockport.stock.entity.StockPriceYear;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface StockPriceYearRepository extends JpaRepository<StockPriceYear, StockPriceId> {
    List<StockPriceYear> findById_StockIdAndId_DateBetween(Integer stockId, String start, String end);
    List<StockPriceYear> findById_StockId(Integer stockId);
}
