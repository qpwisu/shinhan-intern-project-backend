    package com.example.stockport.news.controller;

    import com.example.stockport.common.response.ApiResponse;
    import com.example.stockport.news.dto.NewsResponseDto;
    import com.example.stockport.news.entity.News;
    import com.example.stockport.news.service.NewsService;
    import lombok.RequiredArgsConstructor;
    import org.springframework.http.HttpStatus;
    import org.springframework.http.ResponseEntity;
    import org.springframework.web.bind.annotation.GetMapping;
    import org.springframework.web.bind.annotation.PathVariable;
    import org.springframework.web.bind.annotation.RequestMapping;
    import org.springframework.web.bind.annotation.RestController;

    import java.util.List;
    import java.util.Map;

    @RestController
    @RequestMapping("/api/news")
    @RequiredArgsConstructor
    public class NewsController {

        private final NewsService newsService;

        @GetMapping("/stock/{stockId}")
        public ApiResponse<List<NewsResponseDto>> getNewsByStock(@PathVariable Integer stockId) {
            List<NewsResponseDto> response = newsService.getNewsByStockId(stockId);
            return ApiResponse.success(HttpStatus.OK, "뉴스 조회 성공", response);
        }

        @GetMapping("/product/{hscodeId}")
        public ApiResponse<List<NewsResponseDto>> getNewsListByHsCode(@PathVariable Integer hscodeId) {
            List<NewsResponseDto> response = newsService.getNewsListByHsCodeId(hscodeId);
            return ApiResponse.success(HttpStatus.OK, "품목 관련 뉴스 조회 성공", response);
        }

        //품목 관련 뉴스 감정 분석 수
        @GetMapping("/product/{hscodeId}/sentiment")
        public ApiResponse<Map<String, Integer>> getSentimentStats(@PathVariable Integer hscodeId) {
            Map<String, Integer> stats = newsService.getSentimentStatsByHsCodeId(hscodeId);
            return ApiResponse.success(HttpStatus.OK, "감성 통계 조회 성공", stats);
        }

        //종목 관련 뉴스 감정 분석 수
        @GetMapping("/stock/{stockId}/sentiment")
        public ApiResponse<Map<String, Integer>> getSentimentStatsByStock(@PathVariable Integer stockId) {
            Map<String, Integer> stats = newsService.getSentimentStatsByStockId(stockId);
            return ApiResponse.success(HttpStatus.OK, "종목 감성 통계 조회 성공", stats);
        }
        @GetMapping("/latest")
        public ApiResponse<List<NewsResponseDto>> getLatestNews() {
            List<NewsResponseDto> dto = newsService.getLatestNews();
            return ApiResponse.success(HttpStatus.OK, "최신 뉴스 10건 조회 성공", dto);
        }

    }