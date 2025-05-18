package com.example.stockport.graph.repository;

import com.example.stockport.products.entity.StockHsMapping;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface StockHsMappingRepository extends JpaRepository<StockHsMapping, Integer> {

    // fetch join으로 stock을 함께 불러옴
    @Query("""
        SELECT m FROM StockHsMapping m
        JOIN FETCH m.stock
        WHERE m.hsCode.hsCodeId = :hscodeId
          AND m.mappingId IN (
              SELECT MIN(m2.mappingId)
              FROM StockHsMapping m2
              GROUP BY m2.stock.stockId, m2.hsCode.hsCodeId
          )
    """)
    List<StockHsMapping> findByHsCode_HsCodeIdFetchStock(@Param("hscodeId") Integer hscodeId);



    List<StockHsMapping> findByStock_StockId(Integer stockId);

    @Query(value = """
        SELECT 
                s.stock_id        AS stockId,
               s.company_name    AS companyName,
               s.ticker          AS ticker,
               s.market_type     AS marketType,
               h.hs_code_id      AS hsCodeId,
               h.hs_code         AS hsCode,
               h.hs_name         AS hsName
        FROM   stock_hs_mapping m
        JOIN   stock s   ON m.stock_id   = s.stock_id
        JOIN   hscode h  ON m.hs_code_id = h.hs_code_id
        """, nativeQuery = true)
    List<JoinRow> findAllJoined();

    @Query("""
        SELECT m FROM StockHsMapping m
        JOIN FETCH m.stock
        WHERE m.hsCode.hsCodeId in :ids
          AND m.mappingId IN (
              SELECT MIN(m2.mappingId)
              FROM StockHsMapping m2
              GROUP BY m2.stock.stockId, m2.hsCode.hsCodeId
          )
    """)
    List<StockHsMapping> findAllByHsIdsFetchStock(@Param("ids") List<Integer> ids);

}