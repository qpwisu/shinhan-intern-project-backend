package com.example.stockport.products.entity;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "stock")
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
@AllArgsConstructor
@Builder
public class Stock {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "stock_id")
    private Integer stockId;

    private String ticker;

    @Column(name = "company_name")
    private String companyName;

    @Column(name = "market_type")
    private String marketType;

    private String sector;

    @Column(name = "company_overview")
    private String companyOverview;

    @Column(name = "stock_type")
    private String stockType;

    @Column(name = "created_at")
    private java.time.LocalDateTime createdAt;

    @Column(name = "updated_at")
    private java.time.LocalDateTime updatedAt;
}