package com.example.stockport.news.repository;

import com.example.stockport.news.entity.News;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface NewsRepository extends JpaRepository<News, Integer> {
    List<News> findByStock_StockIdOrderByDatetimeDesc(Integer stockId);

    List<News> findByStock_StockIdInOrderByDatetimeDesc(List<Integer> stockIds);

    List<News> findTop30ByOrderByDatetimeDesc();

}