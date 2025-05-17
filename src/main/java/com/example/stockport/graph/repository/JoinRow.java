// JoinRow.java
package com.example.stockport.graph.repository;
public interface JoinRow {
    Integer getStockId();
    String  getCompanyName();
    String  getTicker();
    String  getMarketType();
    Integer getHsCodeId();
    String  getHsCode();
    String  getHsName();
    Float getCorr();
}