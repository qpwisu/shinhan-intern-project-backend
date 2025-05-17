package com.example.stockport.products.entity;

import com.example.stockport.stock.entity.Stock;
import com.example.stockport.stock.entity.StockType;
import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "stock_hs_mapping")
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
@AllArgsConstructor
@Builder
public class StockHsMapping {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "mapping_id")
    private Integer mappingId;

    @Enumerated(EnumType.STRING)
    @Column(name = "relation_type")
    private StockType relationType;

    @Column(name = "hs_code_name") // GPT 해설
    private String hscodeName;

    @Column(name = "corr")
    private Float corr;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "hs_code_id")
    private HsCode hsCode;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "stock_id")
    private Stock stock;
}