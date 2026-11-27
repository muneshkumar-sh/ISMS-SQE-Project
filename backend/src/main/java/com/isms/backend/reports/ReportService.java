package com.isms.backend.reports;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

import com.isms.backend.reports.dto.SalesReportResponse;
import com.isms.backend.sales.Sale;
import com.isms.backend.sales.SaleRepository;
import com.isms.backend.sales.SaleService;
import com.isms.backend.sales.dto.SaleResponse;

@Service
@Transactional(readOnly = true)
public class ReportService {

    private final SaleRepository saleRepository;
    private final SaleService saleService;

    public ReportService(
            SaleRepository saleRepository,
            SaleService saleService) {

        this.saleRepository = saleRepository;
        this.saleService = saleService;
    }

    public SalesReportResponse getSalesReport(
            LocalDate startDate,
            LocalDate endDate) {

        if (startDate == null || endDate == null) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Start date and end date are required");
        }

        if (startDate.isAfter(endDate)) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Start date cannot be after end date");
        }

        if (startDate.getYear() < 1000 || endDate.getYear() > 9999
                || endDate.equals(LocalDate.of(9999, 12, 31))) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Unsupported date range");
        }
        LocalDateTime start = startDate.atStartOfDay();
        LocalDateTime end = endDate.plusDays(1).atStartOfDay();

        List<Sale> sales = saleRepository
                .findBySaleDateGreaterThanEqualAndSaleDateLessThanOrderBySaleDateDesc(
                        start, end);

        List<SaleResponse> saleResponses = sales.stream()
                .map(saleService::toSaleResponse)
                .toList();

        BigDecimal totalRevenue = sales.stream()
                .map(Sale::getTotalAmount)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        return new SalesReportResponse(
                startDate,
                endDate,
                (long) sales.size(),
                totalRevenue,
                saleResponses
        );
    }
}