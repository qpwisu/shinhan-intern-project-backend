package com.example.stockport.news.service;

import com.example.stockport.news.dto.NewsResponseDto;
import com.example.stockport.news.repository.NewsRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class NewsServiceImpl implements NewsService {

    private final NewsRepository newsRepository;

    @Override
    public List<NewsResponseDto> getNewsByStockId(Integer stockId) {
        return newsRepository.findByStock_StockIdOrderByDatetimeDesc(stockId)
                .stream()
                .map(news -> NewsResponseDto.builder()
                        .newsId(news.getNewsId())
                        .stockId(news.getStock().getStockId())
                        .title(news.getTitle())
                        .imageOriginLink(news.getImageOriginLink())
                        .officeName(news.getOfficeName())
                        .datetime(news.getDatetime())
                        .sentiment(news.getSentiment())
                        .build())
                .collect(Collectors.toList());
    }

}