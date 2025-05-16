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
    @Query(value = """
SELECT  t.hs_code_id        AS hsCodeId,
        h.hs_code           AS hsCode,
        h.hs_name           AS hsName,
        SUM(
            CASE WHEN :direction = 'export'
                 THEN t.export_value
                 ELSE t.import_value END) AS totalValue
FROM    trade_stat t
JOIN    hscode h ON h.hs_code_id = t.hs_code_id
WHERE   t.country = :country
  AND   (t.year * 100 + t.month) >= :fromYm
GROUP BY t.hs_code_id, h.hs_code, h.hs_name
ORDER BY totalValue DESC
LIMIT   :limit
""", nativeQuery = true)
    List<Map<String, Object>> findRankedHs(@Param("country")   String country,
                                           @Param("direction") String direction,
                                           @Param("fromYm")    Integer fromYm,
                                           @Param("limit")     int limit);
}