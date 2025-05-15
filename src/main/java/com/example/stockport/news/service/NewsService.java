package com.example.stockport.news.service;

import com.example.stockport.news.dto.NewsResponseDto;

import java.util.List;


public interface NewsService {
    List<NewsResponseDto> getNewsByStockId(Integer stockId);
}