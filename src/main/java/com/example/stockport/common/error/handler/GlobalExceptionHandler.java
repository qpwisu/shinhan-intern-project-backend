package com.example.stockport.common.error.handler;

import com.example.stockport.common.error.exception.*;
import com.example.stockport.common.response.CommonResponse;
import com.example.stockport.common.response.ErrorResponse;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import com.example.stockport.common.error.*;
/*사용법
if (userBalance.compareTo(orderAmount) < 0) {
            throw new InsufficientBalanceException("예수금이 부족합니다.");
        }*/

@Slf4j
@RestControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler(StockNotFoundException.class)
    protected ResponseEntity<CommonResponse> handleStockNotFound(StockNotFoundException e) {
        log.warn("[종목 없음]: {}", e.getMessage());
        return buildErrorResponse(ErrorCode.STOCK_NOT_FOUND, e.getMessage());
    }

    @ExceptionHandler(HsCodeNotFoundException.class)
    protected ResponseEntity<CommonResponse> handleHsCodeNotFound(HsCodeNotFoundException e) {
        log.warn("[품목 없음]: {}", e.getMessage());
        return buildErrorResponse(ErrorCode.HS_CODE_NOT_FOUND, e.getMessage());
    }

    @ExceptionHandler(Exception.class)
    protected ResponseEntity<CommonResponse> handleGeneralException(Exception e) {
        log.error("[서버 오류]: {}", e.getMessage(), e);
        return buildErrorResponse(ErrorCode.INTERNAL_SERVER_ERROR, e.getMessage());
    }
    @ExceptionHandler(RelatedStockNotFoundException.class)
    protected ResponseEntity<CommonResponse> handleRelatedStockNotFound(RelatedStockNotFoundException e) {
        log.warn("[관련 종목 없음]: {}", e.getMessage());
        return buildErrorResponse(ErrorCode.RELATED_STOCK_NOT_FOUND, e.getMessage());
    }

    @ExceptionHandler(TradeStatNotFoundException.class)
    protected ResponseEntity<CommonResponse> handleTradeStatNotFound(TradeStatNotFoundException e) {
        log.warn("[무역 통계 없음]: {}", e.getMessage());
        return buildErrorResponse(ErrorCode.TRADE_STAT_NOT_FOUND, e.getMessage());
    }

    @ExceptionHandler(HsSuggestionFetchFailedException.class)
    protected ResponseEntity<CommonResponse> handleHsSuggestionFail(HsSuggestionFetchFailedException e) {
        log.warn("[HS 제안어 실패]: {}", e.getMessage());
        return buildErrorResponse(ErrorCode.HS_SUGGESTION_FETCH_FAIL, e.getMessage());
    }

    @ExceptionHandler(HsSearchNoResultException.class)
    protected ResponseEntity<CommonResponse> handleHsSearchNoResult(HsSearchNoResultException e) {
        log.warn("[HS 검색 결과 없음]: {}", e.getMessage());
        return buildErrorResponse(ErrorCode.HS_SEARCH_NO_RESULT, e.getMessage());
    }

    @ExceptionHandler(TradeRankNotFoundException.class)
    protected ResponseEntity<CommonResponse> handleTradeRankNotFound(TradeRankNotFoundException e) {
        log.warn("[무역 랭킹 없음]: {}", e.getMessage());
        return buildErrorResponse(ErrorCode.TRADE_RANK_NOT_FOUND, e.getMessage());
    }

    @ExceptionHandler(InvalidChartTypeException.class)
    protected ResponseEntity<CommonResponse> handleInvalidChartType(InvalidChartTypeException e) {
        log.warn("[차트 타입 오류]: {}", e.getMessage());
        return buildErrorResponse(ErrorCode.INVALID_CHART_TYPE, e.getMessage());
    }

    @ExceptionHandler(StockRedisDataNotFoundException.class)
    protected ResponseEntity<CommonResponse> handleStockRedisDataNotFound(StockRedisDataNotFoundException e) {
        log.warn("[Redis 주가 정보 없음]: {}", e.getMessage());
        return buildErrorResponse(ErrorCode.STOCK_REDIS_DATA_NOT_FOUND, e.getMessage());
    }


    // 공통 응답 생성 함수
    private ResponseEntity<CommonResponse> buildErrorResponse(ErrorCode errorCode, String message) {
        ErrorResponse error = ErrorResponse.builder()
                .status(errorCode.getStatus().value())
                .code(errorCode.getCode())
                .message(message != null ? message : errorCode.getMessage())
                .build();

        CommonResponse response = CommonResponse.builder()
                .success(false)
                .error(error)
                .build();

        return ResponseEntity.status(errorCode.getStatus()).body(response);
    }


}