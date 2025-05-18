package com.example.stockport.products.repository;

import com.example.stockport.products.entity.StockHsMapping;
import com.example.stockport.products.entity.TradeStat;
import io.lettuce.core.dynamic.annotation.Param;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.List;
import java.util.Map;

public interface TradeStatRepository extends JpaRepository<TradeStat, Integer> {
    List<TradeStat> findByHsCodeIdAndCountry(Integer hsCodeId, String country);
    // TradeStatRepository.java
    @Query(value = """
SELECT
  t.hs_code_id    AS hsCodeId,
  h.hs_code       AS hsCode,
  h.hs_name       AS hsName,
  t.export_value  AS exportTotal,
  t.import_value  AS importTotal
FROM trade_stat t
JOIN hscode h
  ON h.hs_code_id = t.hs_code_id
WHERE
  t.country = :country
  AND (t.year * 100 + t.month) = (
    -- 국가별 가장 최신 연월
    SELECT MAX(year * 100 + month)
    FROM trade_stat
    WHERE country = :country
  )
ORDER BY
  CASE WHEN :direction = 'export' THEN t.export_value
       ELSE t.import_value
  END DESC
LIMIT :limit
""", nativeQuery = true)
    List<Map<String,Object>> findLatestMonthRankedHs(
            @Param("country")   String country,
            @Param("direction") String direction,
            @Param("limit")     int limit
    );
}