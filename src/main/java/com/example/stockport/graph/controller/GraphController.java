// GraphController.java
package com.example.stockport.graph.controller;

import com.example.stockport.common.response.ApiResponse;
import com.example.stockport.graph.dto.GraphResponse;
import com.example.stockport.graph.service.GraphService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/graph")
@RequiredArgsConstructor
public class GraphController {

    private final GraphService service;

    @GetMapping("/all")
    public ApiResponse<GraphResponse> all(@RequestParam(defaultValue = "10") int maxDegree)  {
        return ApiResponse.success(HttpStatus.OK, "전체 네트워크 그래프 데이터 조회 성공", service.full(maxDegree));
    }

    @GetMapping("/hs/{centerHsId}")
    public ApiResponse<GraphResponse> byHs(@PathVariable Integer centerHsId,
                                           @RequestParam(defaultValue = "2") int depth,
                                           @RequestParam(defaultValue = "10") int maxDegree) {
        return ApiResponse.success(HttpStatus.OK, "품목 네트워크 그래프 데이터 조회 성공",
                service.fromHs(centerHsId, depth, maxDegree));
    }

    @GetMapping("/stock/{centerStockId}")
    public ApiResponse<GraphResponse> byStock(@PathVariable Integer centerStockId,
                                              @RequestParam(defaultValue = "2") int depth,
                                              @RequestParam(defaultValue = "10") int maxDegree) {
        return ApiResponse.success(HttpStatus.OK, "종목 네트워크 그래프 데이터 조회 성공",
                service.fromStock(centerStockId, depth, maxDegree));
    }
}