package com.example.stockport.products.entity;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "trade_stat")
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
@AllArgsConstructor
@Builder
public class TradeStat {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "tradestat_id")
    private Integer tradestatId;

    private String country;

    private Integer year;

    private Integer month;

    @Column(name = "export_value")
    private Long exportValue;

    @Column(name = "import_value")
    private Long importValue;

    @Column(name = "export_weight")
    private Float exportWeight;

    @Column(name = "import_weight")
    private Float importWeight;

    @Column(name = "hs_code_id")
    private Integer hsCodeId; // 단방향 문자열로만 사용
}