package com.example.stockport.news.dto;

import com.example.stockport.news.Enum.Sentiment;
import com.example.stockport.news.entity.News;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;

import java.time.LocalDateTime;

@Getter
@Builder
@AllArgsConstructor
public class NewsResponseDto {
    private Integer newsId;
    private Integer stockId;
    private String title;
    private String imageOriginLink;
    private String officeName;
    private String datetime;
    private Sentiment sentiment; //호재,악재,중립
    private String newsOriginLink;
}
