package com.isms.backend.dashboard;

import java.math.BigDecimal;
import java.util.List;
import com.isms.backend.reports.dto.LowStockItemResponse;
import java.time.LocalDate;
import java.time.LocalDateTime;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.isms.backend.dashboard.dto.DashboardResponse;
import com.isms.backend.sales.SaleRepository;
import com.isms.backend.reports.InventoryReportService;

@Service
@Transactional(readOnly = true)
public class DashboardService {

    private final SaleRepository saleRepository;

    private final InventoryReportService inventoryReportService;

    public DashboardService(SaleRepository saleRepository, InventoryReportService inventoryReportService) {
        this.saleRepository = saleRepository;
        this.inventoryReportService = inventoryReportService;
    }

    public List<LowStockItemResponse> getLowStockProducts() {
        return inventoryReportService.getLowStockProducts();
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

        var inventory = inventoryReportService.getInventoryReport();

        return new DashboardResponse(
                totalSales,
                totalRevenue,
                todaySales,
                todayRevenue,
                inventory.totalProducts(),
                inventory.totalUnits(),
                inventory.lowStockProducts(),
                inventory.outOfStockProducts(),
                inventory.inventoryValue()
        );
    }
}