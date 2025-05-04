package com.example.stockport.common.error.handler;
/*사용법
if (userBalance.compareTo(orderAmount) < 0) {
            throw new InsufficientBalanceException("예수금이 부족합니다.");
        }*/


import com.example.stockport.common.response.CommonResponse;
import com.example.stockport.common.response.ErrorResponse;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import com.example.stockport.common.error.*;

@Slf4j
@RestControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler(Exception.class)
    protected ResponseEntity<CommonResponse> handleGeneralException(Exception e) {
        log.error("[서버 오류]: {}", e.getMessage());

        ErrorCode errorCode = ErrorCode.INTERNAL_SERVER_ERROR;

        ErrorResponse error = ErrorResponse.builder()
                .status(errorCode.getStatus().value())
                .message(errorCode.getMessage())
                .code(errorCode.getCode())
                .build();

        CommonResponse response = CommonResponse.builder()
                .success(false)
                .error(error)
                .build();

        return ResponseEntity.status(errorCode.getStatus()).body(response);

    }


}