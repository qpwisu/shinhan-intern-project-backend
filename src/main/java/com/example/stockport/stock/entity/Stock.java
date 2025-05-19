package com.example.stockport.stock.entity;

import com.example.stockport.products.entity.StockHsMapping;
import jakarta.persistence.*;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.*;
import org.hibernate.annotations.ColumnDefault;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;

@Entity
@Getter
@Builder
@AllArgsConstructor
@NoArgsConstructor(access = AccessLevel.PROTECTED)
@Table(name = "stock")
public class Stock {
    @Id
    @Column(name = "stock_id", nullable = false)
    private Integer stockId;

    @Size(max = 32)
    @NotNull
    @Column(name = "ticker", nullable = false, length = 32)
    private String ticker;

    @Size(max = 255)
    @Column(name = "company_name")
    private String companyName;

    @Column(name = "company_overview")
    private String companyOverview;

    @Size(max = 255)
    @Column(name = "company_name_us")
    private String companyNameUs;

    @Size(max = 64)
    @Column(name = "market_cap", length = 64)
    private String marketCap;

    @Enumerated(EnumType.STRING)
    @Column(name = "market_type")
    private MarketType marketType;

    @Size(max = 128)
    @Column(name = "sector", length = 128)
    private String sector;

    @Column(name = "dividend_yield")
    private Float dividendYield;

    @Column(name = "sale_account")
    private Float saleAccount;

    @Column(name = "bsop_prti")
    private Float bsopPrti;

    @Column(name = "thtr_ntin")
    private Float thtrNtin;

    @Column(name = "roe_val")
    private Float roeVal;

    @Column(name = "eps")
    private Float eps;

    @Size(max = 32)
    @Column(name = "per", length = 32)
    private String per;

    @Size(max = 32)
    @Column(name = "pbr", length = 32)
    private String pbr;

    @Column(name = "grs")
    private Float grs;

    @Column(name = "bsop_prfi_inrt")
    private Float bsopPrfiInrt;

    @Column(name = "ntin_inrt")
    private Float ntinInrt;

    @Column(name = "lblt_rate")
    private Float lbltRate;

    @Column(name = "crnt_rate")
    private Float crntRate;

    @Column(name = "sps")
    private Float sps;

    @Column(name = "bps")
    private Float bps;

    @Column(name = "foreigner_ratio")
    private Float foreignerRatio;

    @ColumnDefault("CURRENT_TIMESTAMP")
    @Column(name = "created_at")
    private Instant createdAt;

    @ColumnDefault("CURRENT_TIMESTAMP")
    @Column(name = "updated_at")
    private Instant updatedAt;

    @Enumerated(EnumType.STRING)
    @Column(name = "stock_type")
    private StockType stockType;

    @OneToMany(mappedBy = "stock", fetch = FetchType.LAZY)
    private List<StockHsMapping> stockHsMappings = new ArrayList<>();

    @Column(name = "market_cap_cal")
    private Long marketCapCal;
}