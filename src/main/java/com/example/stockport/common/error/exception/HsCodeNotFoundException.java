package com.example.stockport.common.error.exception;

public class HsCodeNotFoundException extends RuntimeException {
    public HsCodeNotFoundException(Integer hsCodeId) {
        super("품목 ID(" + hsCodeId + ")에 해당하는 데이터를 찾을 수 없습니다.");
    }
}