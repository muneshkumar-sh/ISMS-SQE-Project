package com.isms.backend.sales;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

@Repository
public interface SaleRepository extends JpaRepository<Sale, Long> {

    List<Sale> findBySoldBy(Long soldBy);

    @Query("SELECT COALESCE(SUM(s.totalAmount), 0) FROM Sale s")
    BigDecimal calculateTotalRevenue();

    long countBySaleDateGreaterThanEqualAndSaleDateLessThan(
            LocalDateTime start, LocalDateTime end);

    @Query("""
        SELECT COALESCE(SUM(s.totalAmount), 0)
        FROM Sale s
        WHERE s.saleDate >= :start
        AND s.saleDate < :end
        """)
    BigDecimal calculateRevenueBetween(
            @Param("start") LocalDateTime start,
            @Param("end") LocalDateTime end);

    List<Sale> findBySaleDateGreaterThanEqualAndSaleDateLessThanOrderBySaleDateDesc(
            LocalDateTime start,
            LocalDateTime end);
}