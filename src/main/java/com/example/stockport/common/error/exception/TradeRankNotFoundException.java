package com.example.stockport.common.error.exception;

public class TradeRankNotFoundException extends RuntimeException {
    public TradeRankNotFoundException(String country, String direction) {
        super(country + "의 " + direction + " 랭킹 정보를 찾을 수 없습니다.");
    }
}