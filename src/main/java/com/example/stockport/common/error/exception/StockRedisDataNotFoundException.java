package com.example.stockport.common.error.exception;

public class StockRedisDataNotFoundException extends RuntimeException {
    public StockRedisDataNotFoundException(String ticker) {
        super("종목의 Redis 데이터를 찾을 수 없습니다. (ticker: " + ticker + ")");
    }
}