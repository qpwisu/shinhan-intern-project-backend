package com.example.stockport.products.service;

import com.example.stockport.products.dto.*;

import java.util.List;

public interface ProductsService {

    ProductDetailResponse getProductDetail(Integer hscodeId);

    RelatedStockResponse getRelatedStocks(Integer hscodeId, int limit);

    TradeStatResponse getTradeStats(Integer hscodeId);
    List<HsSuggestion> suggestHs(String keyword);
    List<ProductSearchResponseDTO> searchProducts(String keyword, int stockLimit);
    TradeRankResponse getTradeRank(String country, String direction, int limit);

}
