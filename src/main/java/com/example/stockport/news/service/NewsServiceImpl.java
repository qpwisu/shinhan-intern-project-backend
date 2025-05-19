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
        Set<String> seenLinks = new HashSet<>();
        return newsRepository
                .findByStock_StockIdOrderByDatetimeDesc(stockId)
                .stream()
                // 중복된 링크는 첫 건만 통과
                .filter(news -> seenLinks.add(news.getNewsOriginLink()))
                .map(this::toDto)
                .collect(Collectors.toList());
    }

    @Override
    public List<NewsResponseDto> getNewsListByHsCodeId(Integer hscodeId) {
        // 먼저 HS 코드에 매핑된 stockId 리스트를 가져오고
        List<Integer> stockIds = stockHsMappingRepository
                .findByHsCode_HsCodeIdFetchStock(hscodeId)
                .stream()
                .map(mapping -> mapping.getStock().getStockId())
                .toList();

        Set<String> seenLinks = new HashSet<>();
        return newsRepository
                .findByStock_StockIdInOrderByDatetimeDesc(stockIds)
                .stream()
                // 중복된 링크는 첫 건만 통과
                .filter(news -> seenLinks.add(news.getNewsOriginLink()))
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
        // 원본 링크 가져오기
        String imageLink = news.getImageOriginLink();
        // null 혹은 "nan"인 경우 공백 문자열로 대체
        if (imageLink == null || "nan".equalsIgnoreCase(imageLink)) {
            imageLink = " ";
        }

        return NewsResponseDto.builder()
                .newsId(news.getNewsId())
                .stockId(news.getStock().getStockId())
                .title(news.getTitle())
                .imageOriginLink(imageLink)   // 빈 문자열(" ") 혹은 원하는 공백으로 반환
                .officeName(news.getOfficeName())
                .datetime(news.getDatetime().toString())
                .sentiment(news.getSentiment())
                .newsOriginLink(news.getNewsOriginLink())
                .build();
    }




}