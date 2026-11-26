package com.isms.backend.dashboard;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.isms.backend.dashboard.dto.DashboardResponse;
import com.isms.backend.sales.SaleRepository;

@Service
@Transactional(readOnly = true)
public class DashboardService {

    private final SaleRepository saleRepository;

    public DashboardService(SaleRepository saleRepository) {
        this.saleRepository = saleRepository;
    }

    public DashboardResponse getDashboardSummary() {

        LocalDate today = LocalDate.now();

        LocalDateTime start = today.atStartOfDay();

        LocalDateTime end = today.plusDays(1).atStartOfDay();

        long totalSales = saleRepository.count();

        BigDecimal totalRevenue =
                saleRepository.calculateTotalRevenue();

        long todaySales =
                saleRepository
                .countBySaleDateGreaterThanEqualAndSaleDateLessThan(
                        start, end);

        BigDecimal todayRevenue =
                saleRepository.calculateRevenueBetween(start, end);

        return new DashboardResponse(
                totalSales,
                totalRevenue,
                todaySales,
                todayRevenue
        );
    }
}