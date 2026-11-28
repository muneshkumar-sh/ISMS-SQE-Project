package com.isms.backend.reports.dto;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

import com.isms.backend.sales.dto.SaleResponse;

public record SalesReportResponse(

    LocalDate startDate,
    LocalDate endDate,
    Long totalSales,
    BigDecimal totalRevenue,
    List<SaleResponse> sales

) {
}