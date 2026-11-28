package com.isms.backend.reports;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

import com.isms.backend.sales.SaleRepository;
import com.isms.backend.sales.SaleService;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ReportServiceTest {

    @Mock
    private SaleRepository saleRepository;

    @Mock
    private SaleService saleService;

    @InjectMocks
    private ReportService reportService;

    @Test
    void shouldReturnEmptyReportWhenNoSalesExist() {

        LocalDate start = LocalDate.of(2026, 11, 1);
        LocalDate end = LocalDate.of(2026, 11, 30);

        when(saleRepository
                .findBySaleDateGreaterThanEqualAndSaleDateLessThanOrderBySaleDateDesc(
                        start.atStartOfDay(),
                        end.plusDays(1).atStartOfDay()))
                .thenReturn(List.of());

        var result = reportService.getSalesReport(start, end);

        assertEquals(start, result.startDate());
        assertEquals(end, result.endDate());
        assertEquals(0L, result.totalSales());
        assertEquals(BigDecimal.ZERO, result.totalRevenue());
        assertTrue(result.sales().isEmpty());

        verifyNoInteractions(saleService);
    }

    @Test
    void shouldRejectInvalidDateRange() {

        LocalDate start = LocalDate.of(2026, 11, 30);
        LocalDate end = LocalDate.of(2026, 11, 1);

        var exception = assertThrows(
                ResponseStatusException.class,
                () -> reportService.getSalesReport(start, end)
        );

        assertEquals(HttpStatus.BAD_REQUEST,
                exception.getStatusCode());

        verifyNoInteractions(saleRepository, saleService);
    }

    @Test
    void shouldRejectMissingDates() {

        var exception = assertThrows(
                ResponseStatusException.class,
                () -> reportService.getSalesReport(null, null)
        );

        assertEquals(HttpStatus.BAD_REQUEST,
                exception.getStatusCode());

        verifyNoInteractions(saleRepository, saleService);
    }
}