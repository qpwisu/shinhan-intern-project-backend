package com.example.stockport.products.service;

import com.example.stockport.products.dto.*;
import com.example.stockport.products.entity.HsCode;

import java.util.List;

public interface ProductsService {

    ProductDetailResponse getProductDetail(Integer hscodeId);

    RelatedStockResponse getRelatedStocks(Integer hscodeId, int limit);

    TradeStatResponse getTradeStats(Integer hscodeId);
    List<HsCode> suggestHs(String keyword);
    List<ProductSearchResponseDTO> searchProducts(String keyword,List<HsCode> list);
    TradeRankResponse getTradeRank(String country, String direction, int limit);

}
