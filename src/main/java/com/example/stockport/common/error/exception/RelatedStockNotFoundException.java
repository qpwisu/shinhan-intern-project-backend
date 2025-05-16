package com.example.stockport.common.error.exception;


public class RelatedStockNotFoundException extends RuntimeException {
    public RelatedStockNotFoundException(Integer hsCodeId) {
        super("품목 ID(" + hsCodeId + ")에 관련된 종목 정보를 찾을 수 없습니다.");
    }
}