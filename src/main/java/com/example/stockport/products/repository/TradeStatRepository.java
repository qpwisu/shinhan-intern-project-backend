package com.example.stockport.products.repository;

import com.example.stockport.products.entity.StockHsMapping;
import com.example.stockport.products.entity.TradeStat;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface TradeStatRepository extends JpaRepository<TradeStat, Integer> {
    List<TradeStat> findByHsCodeIdAndCountry(Integer hsCodeId, String country);

}