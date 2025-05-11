package com.example.stockport.products.repository;

import com.example.stockport.products.entity.HsCode;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface HsCodeRepository extends JpaRepository<HsCode, Integer> {
}