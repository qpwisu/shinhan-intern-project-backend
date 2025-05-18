package com.example.stockport.stock.repository;

import com.example.stockport.stock.entity.StockPriceBase;
import com.example.stockport.stock.entity.StockPriceId;
import com.example.stockport.stock.entity.StockPriceMonth;
import com.example.stockport.stock.entity.StockPriceQuarter;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface StockPriceQuarterRepository extends JpaRepository<StockPriceQuarter, StockPriceId> {
    List<StockPriceQuarter> findById_StockIdAndId_DateBetween(Integer stockId, String start, String end);
    List<StockPriceQuarter> findById_StockId(Integer stockId);
}
