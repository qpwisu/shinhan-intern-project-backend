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
                .map(this::toDtoWithOriginLink)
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
                .map(this::toDtoWithOriginLink)
                .collect(Collectors.toList());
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

    // — 공통 로직: News → NewsResponseDto
    private NewsResponseDto toDtoWithOriginLink(News news) {
        String ticker    = news.getStock().getTicker();
        String articleId = news.getArticleId();
        String officeId  = news.getOfficeId();
        String originLink;

        // ticker가 숫자로만 이루어졌으면 국내뉴스, 아니면 해외뉴스
        if (ticker.matches("\\d+")) {
            // 예: https://n.news.naver.com/article/{officeId}/{articleId}
            originLink = String.format(
                    "https://n.news.naver.com/article/%s/%s",
                    officeId,
                    articleId
            );
        } else {
            // 예: https://m.stock.naver.com/worldstock/stock/{ticker}.O/worldNews/view/fnGuide/{articleId}
            String symbol = ticker.contains(".") ? ticker : ticker + ".O";
            originLink = String.format(
                    "https://m.stock.naver.com/worldstock/stock/%s/worldNews/view/fnGuide/%s",
                    symbol,
                    articleId
            );
        }

        return NewsResponseDto.builder()
                .newsId(news.getNewsId())
                .stockId(news.getStock().getStockId())
                .title(news.getTitle())
                .imageOriginLink(news.getImageOriginLink())
                .officeName(news.getOfficeName())
                .datetime(news.getDatetime())   // String 으로 저장되어 있다면 그대로, LocalDateTime 이면 toString()
                .sentiment(news.getSentiment())
                .newsOriginLink(originLink)
                .build();
    }

    @Override
    public List<NewsResponseDto> getLatestNews() {
        List<News> newsList = newsRepository.findTop10ByOrderByDatetimeDesc();
        return newsList.stream()
                .map(this::toDtoWithOriginLink)
                .collect(Collectors.toList());
    }



}