package com.example.stockport.products.repository;

import com.example.stockport.products.entity.StockHsMapping;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface StockHsMappingRepository extends JpaRepository<StockHsMapping, Integer> {

    // fetch join으로 stock을 함께 불러옴
    @Query("SELECT m FROM StockHsMapping m JOIN FETCH m.stock WHERE m.hsCode.hsCodeId = :hscodeId")
    List<StockHsMapping> findByHsCode_HsCodeIdFetchStock(@Param("hscodeId") Integer hscodeId);

    List<StockHsMapping> findByStock_StockId(Integer stockId);
}