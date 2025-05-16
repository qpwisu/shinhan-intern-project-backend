package com.example.stockport.common.error.exception;

public class TradeStatNotFoundException extends RuntimeException {
    public TradeStatNotFoundException(Integer hsCodeId) {
        super("품목 ID(" + hsCodeId + ")에 대한 무역 통계 정보가 없습니다.");
    }
}