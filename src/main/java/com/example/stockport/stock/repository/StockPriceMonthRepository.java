package com.example.stockport.stock.repository;

import com.example.stockport.stock.entity.StockPriceBase;
import com.example.stockport.stock.entity.StockPriceDay;
import com.example.stockport.stock.entity.StockPriceId;
import com.example.stockport.stock.entity.StockPriceMonth;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface StockPriceMonthRepository extends JpaRepository<StockPriceMonth, StockPriceId> {
    List<StockPriceMonth> findById_StockIdAndId_DateBetween(Integer stockId, String start, String end);
    List<StockPriceMonth> findById_StockId(Integer stockId);
}
