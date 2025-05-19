package com.example.stockport.news.entity;

import com.example.stockport.news.Enum.Sentiment;
import com.example.stockport.stock.entity.Stock;
import jakarta.persistence.*;
import lombok.*;


@Entity
@Table(name = "news")
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
@AllArgsConstructor
@Builder
public class News {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer newsId;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "stock_id", nullable = false)
    private Stock stock;

    private String ticker;

    private String companyName;

    private String officeName;

    private String officeId;

    private String newsOriginLink;

    private String datetime;

    private String title;

    @Column(length = 500)
    private String body;

    private String imageOriginLink;

    private String articleId;

    @Enumerated(EnumType.STRING)
    private Sentiment sentiment; //호재,악재,중립


}