package com.isms.backend.sales;

import java.math.BigDecimal;
import java.time.LocalDateTime;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.PrePersist;
import jakarta.persistence.Table;

@Entity
@Table(name = "sales")
public class Sale {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "total_amount", nullable = false,
            precision = 18, scale = 2)
    private BigDecimal totalAmount;

    @Column(name = "sale_date", nullable = false,
            updatable = false)
    private LocalDateTime saleDate;

    @Column(name = "sold_by", nullable = false)
    private Long soldBy;

    protected Sale() {
        // Required by JPA
    }

    public Sale(BigDecimal totalAmount, Long soldBy) {
        this.totalAmount = totalAmount;
        this.soldBy = soldBy;
    }

    @PrePersist
    protected void onCreate() {
        saleDate = LocalDateTime.now();
    }

    public Long getId() {
        return id;
    }

    public BigDecimal getTotalAmount() {
        return totalAmount;
    }

    public LocalDateTime getSaleDate() {
        return saleDate;
    }

    public Long getSoldBy() {
        return soldBy;
    }
}
