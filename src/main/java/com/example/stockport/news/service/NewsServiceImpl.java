package com.example.stockport.news.service;

import com.example.stockport.graph.repository.StockHsMappingRepository;
import com.example.stockport.news.dto.NewsResponseDto;
import com.example.stockport.news.entity.News;
import com.example.stockport.news.repository.NewsRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.*;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class NewsServiceImpl implements NewsService {

    private final NewsRepository newsRepository;
    private final StockHsMappingRepository stockHsMappingRepository;

    @Override
    public List<NewsResponseDto> getNewsByStockId(Integer stockId) {
        return newsRepository
                .findByStock_StockIdOrderByDatetimeDesc(stockId)
                .stream()
                .map(this::toDto)
                .collect(Collectors.toList());
    }

    @Override
    public List<NewsResponseDto> getNewsListByHsCodeId(Integer hscodeId) {
        List<Integer> stockIds = stockHsMappingRepository
                .findByHsCode_HsCodeIdFetchStock(hscodeId)
                .stream()
                .map(mapping -> mapping.getStock().getStockId())
                .toList();

        return newsRepository
                .findByStock_StockIdInOrderByDatetimeDesc(stockIds)
                .stream()
                .map(this::toDto)
                .collect(Collectors.toList());
    }

    @Override
    public Map<String, Integer> getSentimentStatsByHsCodeId(Integer hscodeId) {
        List<Integer> stockIds = stockHsMappingRepository
                .findByHsCode_HsCodeIdFetchStock(hscodeId)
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
        Set<String> seenLinks = new HashSet<>();

        return newsRepository
                .findTop30ByOrderByDatetimeDesc()
                .stream()
                .filter(news -> seenLinks.add(news.getNewsOriginLink()))
                .map(this::toDto)
                .limit(10)
                .collect(Collectors.toList());
    }


    // ── 공통 로직: News → NewsResponseDto
    private NewsResponseDto toDto(News news) {
        return NewsResponseDto.builder()
                .newsId(news.getNewsId())
                .stockId(news.getStock().getStockId())
                .title(news.getTitle())
                .imageOriginLink(news.getImageOriginLink())
                .officeName(news.getOfficeName())
                // String으로 저장되어 있으면 그대로, LocalDateTime이면 toString()
                .datetime(news.getDatetime().toString())
                .sentiment(news.getSentiment())
                // DB에 저장된 newsOriginLink 사용
                .newsOriginLink(news.getNewsOriginLink())
                .build();
    }



}