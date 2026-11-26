package com.isms.backend.dashboard;

import java.math.BigDecimal;
import java.time.LocalDateTime;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import com.isms.backend.sales.SaleRepository;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class DashboardServiceTest {

    @Mock
    private SaleRepository saleRepository;

    @InjectMocks
    private DashboardService dashboardService;

    @Test
    void shouldReturnZeroWhenNoSalesExist() {

        when(saleRepository.count()).thenReturn(0L);

        when(saleRepository.calculateTotalRevenue())
                .thenReturn(BigDecimal.ZERO);

        when(saleRepository
                .countBySaleDateGreaterThanEqualAndSaleDateLessThan(
                        any(LocalDateTime.class),
                        any(LocalDateTime.class)))
                .thenReturn(0L);

        when(saleRepository.calculateRevenueBetween(
                any(LocalDateTime.class),
                any(LocalDateTime.class)))
                .thenReturn(BigDecimal.ZERO);

        var result = dashboardService.getDashboardSummary();

        assertEquals(0L, result.totalSales());
        assertEquals(BigDecimal.ZERO, result.totalRevenue());
        assertEquals(0L, result.todaySales());
        assertEquals(BigDecimal.ZERO, result.todayRevenue());
    }

    @Test
    void shouldReturnCorrectSalesSummary() {

        when(saleRepository.count()).thenReturn(10L);

        when(saleRepository.calculateTotalRevenue())
                .thenReturn(new BigDecimal("50000.00"));

        when(saleRepository
                .countBySaleDateGreaterThanEqualAndSaleDateLessThan(
                        any(LocalDateTime.class),
                        any(LocalDateTime.class)))
                .thenReturn(3L);

        when(saleRepository.calculateRevenueBetween(
                any(LocalDateTime.class),
                any(LocalDateTime.class)))
                .thenReturn(new BigDecimal("15000.00"));

        var result = dashboardService.getDashboardSummary();

        assertEquals(10L, result.totalSales());

        assertEquals(new BigDecimal("50000.00"),
                result.totalRevenue());

        assertEquals(3L, result.todaySales());

        assertEquals(new BigDecimal("15000.00"),
                result.todayRevenue());
    }
}