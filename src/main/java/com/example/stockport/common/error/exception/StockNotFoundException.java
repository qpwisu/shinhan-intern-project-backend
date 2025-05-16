package com.example.stockport.common.error.exception;

public class StockNotFoundException extends RuntimeException {
    public StockNotFoundException(Integer stockId) {
        super("종목 ID(" + stockId + ")에 해당하는 데이터를 찾을 수 없습니다.");
    }
}