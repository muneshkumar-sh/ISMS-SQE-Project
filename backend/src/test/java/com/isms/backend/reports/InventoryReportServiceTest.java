package com.isms.backend.reports;

import java.math.BigDecimal;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Sort;
import com.isms.backend.product.Product;
import com.isms.backend.product.ProductRepository;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class InventoryReportServiceTest {
    @Mock ProductRepository products;
    @InjectMocks InventoryReportService service;

    @Test
    void shouldSummarizeEmptyInventory() {
        when(products.findAll(any(Sort.class))).thenReturn(List.of());
        var report = service.getInventoryReport();
        assertEquals(0L, report.totalProducts());
        assertEquals(0L, report.totalUnits());
        assertEquals(0L, report.lowStockProducts());
        assertEquals(0L, report.outOfStockProducts());
        assertEquals(BigDecimal.ZERO, report.inventoryValue());
    }

    @Test
    void shouldIncludeThresholdBoundaryAndOutOfStock() {
        var items = List.of(product(5), product(0), product(6));
        when(products.findAll(any(Sort.class))).thenReturn(items);
        var report = service.getInventoryReport();
        assertEquals(3L, report.totalProducts());
        assertEquals(11L, report.totalUnits());
        assertEquals(2L, report.lowStockProducts());
        assertEquals(1L, report.outOfStockProducts());
        assertEquals(new BigDecimal("110.00"), report.inventoryValue());
        assertTrue(report.products().get(0).lowStock());
        assertFalse(report.products().get(2).lowStock());
    }

    private Product product(int quantity) {
        Product p = mock(Product.class);
        when(p.getPrice()).thenReturn(new BigDecimal("10.00"));
        when(p.getQuantity()).thenReturn(quantity);
        when(p.getLowStockThreshold()).thenReturn(5);
        return p;
    }
}
