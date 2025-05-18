package com.example.stockport.news.service;

import com.example.stockport.graph.repository.StockHsMappingRepository;
import com.example.stockport.news.dto.NewsResponseDto;
import com.example.stockport.news.entity.News;
import com.example.stockport.news.repository.NewsRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class NewsServiceImpl implements NewsService {

    private final NewsRepository newsRepository;
    private final StockHsMappingRepository stockHsMappingRepository;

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

    @Override
    public List<NewsResponseDto> getNewsListByHsCodeId(Integer hscodeId) {
        List<Integer> stockIds = stockHsMappingRepository.findByHsCode_HsCodeIdFetchStock(hscodeId)
                .stream()
                .map(mapping -> mapping.getStock().getStockId())
                .toList();

        return newsRepository.findByStock_StockIdInOrderByDatetimeDesc(stockIds)
                .stream()
                .map(news -> NewsResponseDto.builder()
                        .newsId(news.getNewsId())
                        .stockId(news.getStock().getStockId())
                        .title(news.getTitle())
                        .imageOriginLink(news.getImageOriginLink())
                        .officeName(news.getOfficeName())
                        .datetime(news.getDatetime().toString()) // LocalDateTime → String
                        .sentiment(news.getSentiment())
                        .build())
                .toList();
    }

    @Override
    public Map<String, Integer> getSentimentStatsByHsCodeId(Integer hscodeId) {
        List<Integer> stockIds = stockHsMappingRepository.findByHsCode_HsCodeIdFetchStock(hscodeId)
                .stream()
                .map(mapping -> mapping.getStock().getStockId())
                .toList();

        List<News> newsList = newsRepository.findByStock_StockIdInOrderByDatetimeDesc(stockIds);

        Map<String, Integer> sentimentMap = new HashMap<>();
        sentimentMap.put("호재", 0);
        sentimentMap.put("악재", 0);
        sentimentMap.put("중립", 0);

        for (News news : newsList) {
            String key = news.getSentiment().name();
            sentimentMap.computeIfPresent(key, (k, v) -> v + 1);
        }

        return sentimentMap;
    }

    @Override
    public Map<String, Integer> getSentimentStatsByStockId(Integer stockId) {
        List<News> newsList = newsRepository.findByStock_StockIdOrderByDatetimeDesc(stockId);

        Map<String, Integer> sentimentMap = new HashMap<>();
        sentimentMap.put("호재", 0);
        sentimentMap.put("악재", 0);
        sentimentMap.put("중립", 0);

        for (News news : newsList) {
            String key = news.getSentiment().name();
            sentimentMap.computeIfPresent(key, (k, v) -> v + 1);
        }

        return sentimentMap;
    }

    @Override
    public List<NewsResponseDto> getLatestNews() {
        List<News> newsList = newsRepository.findTop10ByOrderByDatetimeDesc();
        return newsList.stream()
                .map(n -> NewsResponseDto.builder()
                        .newsId(n.getNewsId())
                        .stockId(n.getStock().getStockId())
                        .title(n.getTitle())
                        .imageOriginLink(n.getImageOriginLink())
                        .officeName(n.getOfficeName())
                        .datetime(n.getDatetime())
                        .sentiment(n.getSentiment())
                        .build()
                )
                .collect(Collectors.toList());
    }


}