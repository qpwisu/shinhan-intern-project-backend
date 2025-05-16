package com.example.stockport.common.error;

import lombok.Getter;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;

@Getter
@RequiredArgsConstructor
public enum ErrorCode {

    // 공통 서버
    INTERNAL_SERVER_ERROR(HttpStatus.INTERNAL_SERVER_ERROR, "E500", "서버 내부 오류가 발생했습니다."),
    STOCK_NOT_FOUND(HttpStatus.NOT_FOUND, "E4041", "종목 정보를 찾을 수 없습니다."),
    HS_CODE_NOT_FOUND(HttpStatus.NOT_FOUND, "E4042", "품목 정보를 찾을 수 없습니다."),
    RELATED_STOCK_NOT_FOUND(HttpStatus.NOT_FOUND, "E4043", "관련 종목 정보를 찾을 수 없습니다."),
    TRADE_STAT_NOT_FOUND(HttpStatus.NOT_FOUND, "E4044", "무역 통계 데이터를 찾을 수 없습니다."),
    HS_SUGGESTION_FETCH_FAIL(HttpStatus.BAD_GATEWAY, "E5021", "HS 제안어 조회 실패"),
    HS_SEARCH_NO_RESULT(HttpStatus.NOT_FOUND, "E4045", "검색된 품목 결과 없음"),
    TRADE_RANK_NOT_FOUND(HttpStatus.NOT_FOUND, "E4046", "무역 랭킹 데이터를 찾을 수 없습니다."),
    INVALID_CHART_TYPE(HttpStatus.BAD_REQUEST, "E4001", "지원하지 않는 차트 타입입니다."),
    STOCK_REDIS_DATA_NOT_FOUND(HttpStatus.NOT_FOUND, "E4047", "종목의 Redis 데이터를 찾을 수 없습니다.");


    private final HttpStatus status;
    private final String code;
    private final String message;

    public HttpStatus getStatus() {
        return status;
    }

    public String getCode() {
        return code;
    }

    public String getMessage() {
        return message;
    }
}