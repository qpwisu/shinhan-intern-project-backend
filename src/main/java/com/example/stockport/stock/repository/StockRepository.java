package com.example.stockport.stock.repository;

import com.example.stockport.stock.entity.Stock;
import io.lettuce.core.dynamic.annotation.Param;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface StockRepository extends JpaRepository<Stock, Integer> {
    List<Stock> findByTickerIn(List<String> tickers);

//    List<Stock> findByCompanyNameContainingOrTickerContaining(String keyword, String keyword1);

<<<<<<< Updated upstream
    @Query("SELECT DISTINCT s FROM Stock s LEFT JOIN FETCH s.stockHsMappings WHERE s.companyName LIKE %:keyword% OR s.ticker LIKE %:keyword%")
    List<Stock> findByCompanyNameOrTickerWithMappings(@Param("keyword") String keyword, Pageable pageable);
}

=======
    @Query("SELECT DISTINCT s FROM Stock s LEFT JOIN FETCH s.stockHsMappings WHERE s.companyName LIKE %:keyword% OR s.ticker LIKE %:keyword% order by s.marketCap desc")
    List<Stock> findByCompanyNameOrTickerWithMappings(@Param("keyword") String keyword, Pageable pageable);
}
>>>>>>> Stashed changes
