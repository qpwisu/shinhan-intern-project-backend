package com.example.stockport.products.repository;

import com.example.stockport.products.entity.HsCode;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.Optional;

public interface HsCodeRepository extends JpaRepository<HsCode, Integer> {
    /** PK(hsCodeId)로 HS 코드 문자열(예: "8542")만 조회 */
    @Query("select h.hsCode from HsCode h where h.hsCodeId = :id")
    String findHsCodeById(Integer id);

    @Query("select h from HsCode h where h.hsCode = :code")
    Optional<HsCode> findByHsCode(String code);
}
