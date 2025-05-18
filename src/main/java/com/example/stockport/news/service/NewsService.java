package com.example.stockport.news.service;

import com.example.stockport.news.dto.NewsResponseDto;
import com.example.stockport.news.entity.News;

import java.util.List;
import java.util.Map;


public interface NewsService {
    List<NewsResponseDto> getNewsByStockId(Integer stockId);
    List<NewsResponseDto> getNewsListByHsCodeId(Integer hscodeId);
    Map<String, Integer> getSentimentStatsByHsCodeId(Integer hscodeId);
    Map<String, Integer> getSentimentStatsByStockId(Integer stockId);
    List<NewsResponseDto> getLatestNews();


}