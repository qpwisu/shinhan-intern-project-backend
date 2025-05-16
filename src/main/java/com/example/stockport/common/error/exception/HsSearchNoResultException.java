package com.example.stockport.common.error.exception;

public class HsSearchNoResultException extends RuntimeException {
    public HsSearchNoResultException(String keyword) {
        super("검색어 '" + keyword + "'에 해당하는 품목 정보가 없습니다.");
    }
}