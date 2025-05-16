package com.example.stockport.products.entity;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "hscode")
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
@AllArgsConstructor
@Builder
public class HsCode {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "hs_code_id")
    private Integer hsCodeId;

    @Column(name = "hs_code", nullable = false)
    private String hsCode;

    @Column(name = "hs_name", nullable = false)
    private String hsName;

    @Column(name = "hs_description")
    private String description;
}