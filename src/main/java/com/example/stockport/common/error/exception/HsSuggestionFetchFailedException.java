package com.example.stockport.common.error.exception;

public class HsSuggestionFetchFailedException extends RuntimeException {
    public HsSuggestionFetchFailedException(String keyword) {
        super("HS 제안어 조회에 실패했습니다. (keyword: " + keyword + ")");
    }
}