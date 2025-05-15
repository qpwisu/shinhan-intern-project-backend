package com.example.stockport.stock.entity;

import java.math.BigDecimal;

public interface StockPriceBase {
    StockPriceId getId();

    BigDecimal getOpenPrice();

    BigDecimal getClosePrice();

    BigDecimal getLowPrice();

    BigDecimal getHighPrice();

    BigDecimal getChangeRate();

    Long getVolumn();
}
