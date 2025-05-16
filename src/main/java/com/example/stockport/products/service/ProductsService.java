package com.example.stockport.products.service;

import com.example.stockport.products.dto.HsSuggestion;
import com.example.stockport.products.dto.ProductDetailResponse;
import com.example.stockport.products.dto.RelatedStockResponse;
import com.example.stockport.products.dto.TradeStatResponse;

import java.util.List;

public interface ProductsService {

    ProductDetailResponse getProductDetail(Integer hscodeId);

    RelatedStockResponse getRelatedStocks(Integer hscodeId, int limit);

    TradeStatResponse getTradeStats(Integer hscodeId);
    List<HsSuggestion> suggestHs(String keyword);
}