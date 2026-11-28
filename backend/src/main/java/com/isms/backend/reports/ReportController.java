package com.isms.backend.reports;

import java.time.LocalDate;
import java.util.List;
import com.isms.backend.reports.dto.LowStockItemResponse;

import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.isms.backend.reports.dto.SalesReportResponse;
import com.isms.backend.reports.dto.InventoryReportResponse;

@RestController
@RequestMapping("/api/reports")
public class ReportController {

    private final ReportService reportService;

    private final InventoryReportService inventoryReportService;

    public ReportController(ReportService reportService, InventoryReportService inventoryReportService) {
        this.reportService = reportService;
        this.inventoryReportService = inventoryReportService;
    }

    @GetMapping("/inventory")
    public ResponseEntity<InventoryReportResponse> getInventoryReport() {
        return ResponseEntity.ok(inventoryReportService.getInventoryReport());
    }

    @GetMapping("/low-stock")
    public ResponseEntity<List<LowStockItemResponse>> getLowStockReport() {
        return ResponseEntity.ok(inventoryReportService.getLowStockProducts());
    }

    @GetMapping("/sales")
    public ResponseEntity<SalesReportResponse> getSalesReport(

            @RequestParam("startDate")
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
            LocalDate startDate,

            @RequestParam("endDate")
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
            LocalDate endDate) {

        return ResponseEntity.ok(
                reportService.getSalesReport(startDate, endDate)
        );
    }
}