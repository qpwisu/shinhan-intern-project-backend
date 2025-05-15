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

    @Column(name = "hscode_name") // GPT 해설
    private String hscodeName;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "hscode_id")
    private HsCode hsCode;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "stock_id")
    private Stock stock;
}