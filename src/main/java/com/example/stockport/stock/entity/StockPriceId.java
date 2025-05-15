package com.example.stockport.stock.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;
import jakarta.persistence.Entity;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.*;
import org.hibernate.Hibernate;

import java.io.Serializable;
import java.util.Objects;

@Getter
@Builder
@Embeddable
@AllArgsConstructor
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class StockPriceId implements Serializable {
    private static final long serialVersionUID = 6203034477267180248L;
    @NotNull
    @Column(name = "stock_id", nullable = false)
    private Integer stockId;

    @Size(max = 8)
    @NotNull
    @Column(name = "date", nullable = false, length = 8)
    private String date;

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || Hibernate.getClass(this) != Hibernate.getClass(o)) return false;
        StockPriceId entity = (StockPriceId) o;
        return Objects.equals(this.date, entity.date) &&
                Objects.equals(this.stockId, entity.stockId);
    }

    @Override
    public int hashCode() {
        return Objects.hash(date, stockId);
    }

}