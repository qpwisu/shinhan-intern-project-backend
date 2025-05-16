package com.example.stockport.common.error.exception;

public class InvalidChartTypeException extends RuntimeException {
    public InvalidChartTypeException(String type) {
        super("지원하지 않는 차트 타입입니다: " + type);
    }
}