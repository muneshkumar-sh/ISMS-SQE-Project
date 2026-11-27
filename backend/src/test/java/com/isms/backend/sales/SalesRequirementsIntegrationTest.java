package com.isms.backend.sales;

import java.math.BigDecimal;
import java.sql.Timestamp;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;

import com.isms.backend.product.ProductService;
import com.isms.backend.product.ProductRepository;
import com.isms.backend.product.dto.CreateProductRequest;
import com.isms.backend.product.dto.UpdateProductRequest;
import com.isms.backend.product.stock.StockMovementRepository;
import com.isms.backend.reports.ReportService;
import com.isms.backend.sales.dto.CreateSaleRequest;
import com.isms.backend.sales.dto.SaleItemRequest;
import com.isms.backend.user.Role;
import com.isms.backend.user.User;
import com.isms.backend.user.UserRepository;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.HttpStatus;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.transaction.PlatformTransactionManager;
import org.springframework.transaction.support.TransactionTemplate;
import org.springframework.web.server.ResponseStatusException;

import static org.junit.jupiter.api.Assertions.*;

// Run only against the dedicated integration test database, never production.
@SpringBootTest
class SalesRequirementsIntegrationTest {
    @Autowired SaleService sales;
    @Autowired ProductService productService;
    @Autowired ProductRepository products;
    @Autowired StockMovementRepository movements;
    @Autowired UserRepository users;
    @Autowired ReportService reports;
    @Autowired JdbcTemplate jdbc;
    @Autowired PlatformTransactionManager transactions;
    private final List<Long> userIds = new ArrayList<>();
    private final List<Long> productIds = new ArrayList<>();

    private User seller() {
        var user = users.saveAndFlush(new User("Compliance seller", "req_" + UUID.randomUUID(),
                "test-only-not-a-login-hash", Role.STAFF));
        userIds.add(user.getId());
        return user;
    }

    private Long product(int quantity) {
        var request = new CreateProductRequest();
        request.setSku("req_" + UUID.randomUUID());
        request.setName("Compliance product");
        request.setPrice(new BigDecimal("20.00"));
        request.setQuantity(quantity);
        request.setLowStockThreshold(2);
        Long id = productService.createProduct(request).getId();
        productIds.add(id);
        return id;
    }

    private CreateSaleRequest request(SaleItemRequest... items) {
        return new CreateSaleRequest(List.of(items));
    }

    private void assertStock(Long id, int quantity, int count) {
        assertEquals(quantity, products.findById(id).orElseThrow().getQuantity());
        assertEquals(count, movements.findByProductIdOrderByCreatedAtDesc(id).size());
    }

    private long saleCount(User seller) {
        return jdbc.queryForObject("SELECT COUNT(*) FROM sales WHERE sold_by = ?", Long.class, seller.getId());
    }

    @AfterEach
    void cleanup() {
        for (Long id : userIds) {
            jdbc.update("DELETE FROM sale_items WHERE sale_id IN (SELECT id FROM sales WHERE sold_by = ?)", id);
            jdbc.update("DELETE FROM sales WHERE sold_by = ?", id);
        }
        for (Long id : productIds) {
            jdbc.update("DELETE FROM stock_movements WHERE product_id = ?", id);
            products.deleteById(id);
        }
        for (Long id : userIds) users.deleteById(id);
    }

    @Test
    void multiProductSaleRejectsWholeRequestWhenOneItemHasInsufficientStock() {
        var seller = seller();
        Long first = product(5), second = product(1);
        var ex = assertThrows(ResponseStatusException.class, () -> sales.createSale(
                request(new SaleItemRequest(first, 2), new SaleItemRequest(second, 2)), seller.getUsername()));
        assertEquals(HttpStatus.CONFLICT, ex.getStatusCode());
        assertStock(first, 5, 0);
        assertStock(second, 1, 0);
        assertEquals(0, saleCount(seller));
    }

    @Test
    void multiProductSaleRollsBackAllWritesOnTransactionFailure() {
        var seller = seller();
        Long first = product(5), second = product(4);
        var tx = new TransactionTemplate(transactions);
        assertThrows(IllegalStateException.class, () -> tx.executeWithoutResult(status -> {
            var result = sales.createSale(request(new SaleItemRequest(first, 2),
                    new SaleItemRequest(second, 3)), seller.getUsername());
            assertEquals(2, result.items().size());
            assertEquals(new BigDecimal("100.00"), result.totalAmount());
            throw new IllegalStateException("Simulated failure after both stock movements");
        }));
        assertStock(first, 5, 0);
        assertStock(second, 4, 0);
        assertEquals(0, saleCount(seller));
        for (Long id : List.of(first, second)) {
            assertEquals(0L, jdbc.queryForObject("SELECT COUNT(*) FROM sale_items WHERE product_id = ?", Long.class, id));
        }
    }

    @Test
    void concurrentSalesByDifferentSellersCannotOversell() throws Exception {
        var first = seller();
        var second = seller();
        Long id = product(5);
        var ready = new CountDownLatch(2);
        var start = new CountDownLatch(1);
        try (var pool = Executors.newFixedThreadPool(2)) {
            var a = pool.submit(() -> attempt(first, id, ready, start));
            var b = pool.submit(() -> attempt(second, id, ready, start));
            try {
                assertTrue(ready.await(10, TimeUnit.SECONDS));
            } finally {
                start.countDown();
            }
            var outcomes = List.of(a.get(30, TimeUnit.SECONDS), b.get(30, TimeUnit.SECONDS));
            assertEquals(1, outcomes.stream().filter(Boolean::booleanValue).count());
        }
        assertStock(id, 1, 1);
        assertEquals(1, saleCount(first) + saleCount(second));
    }

    private boolean attempt(User seller, Long id, CountDownLatch ready, CountDownLatch start) throws Exception {
        ready.countDown();
        if (!start.await(10, TimeUnit.SECONDS)) throw new IllegalStateException("Start barrier timed out");
        try {
            sales.createSale(request(new SaleItemRequest(id, 4)), seller.getUsername());
            return true;
        } catch (ResponseStatusException ex) {
            if (ex.getStatusCode() == HttpStatus.CONFLICT) return false;
            throw ex;
        }
    }

    @Test
    void salePriceAndReportRevenueRemainUnchangedAfterProductPriceUpdate() {
        var seller = seller();
        Long id = product(5);
        var sale = sales.createSale(request(new SaleItemRequest(id, 2)), seller.getUsername());
        var original = products.findById(id).orElseThrow();
        var update = new UpdateProductRequest();
        update.setSku(original.getSku());
        update.setName(original.getName());
        update.setPrice(new BigDecimal("50.00"));
        update.setLowStockThreshold(original.getLowStockThreshold());
        productService.updateProduct(id, update);
        var historical = sales.getSaleById(sale.id(), seller.getUsername());
        assertEquals(new BigDecimal("20.00"), historical.items().getFirst().unitPrice());
        assertEquals(new BigDecimal("40.00"), historical.totalAmount());
        LocalDate day = sale.saleDate().toLocalDate();
        var reportSale = reports.getSalesReport(day, day).sales().stream()
                .filter(s -> s.id().equals(sale.id())).findFirst().orElseThrow();
        assertEquals(new BigDecimal("40.00"), reportSale.totalAmount());
        var nextSale = sales.createSale(request(new SaleItemRequest(id, 1)), seller.getUsername());
        assertEquals(new BigDecimal("50.00"), nextSale.totalAmount());
    }

    @Test
    void salesReportIncludesBothDatesAndExcludesAdjacentDays() {
        var seller = seller();
        Long id = product(10);
        LocalDate start = LocalDate.of(2024, 6, 10), end = start.plusDays(1);
        Long before = saleAt(seller, id, start.minusDays(1).atTime(23, 59, 59));
        Long first = saleAt(seller, id, start.atStartOfDay());
        Long last = saleAt(seller, id, end.atTime(23, 59, 59));
        Long after = saleAt(seller, id, end.plusDays(1).atStartOfDay());
        var actual = reports.getSalesReport(start, end).sales().stream().map(s -> s.id()).toList();
        assertTrue(actual.containsAll(List.of(first, last)));
        assertFalse(actual.contains(before));
        assertFalse(actual.contains(after));
    }

    private Long saleAt(User seller, Long id, java.time.LocalDateTime date) {
        var sale = sales.createSale(request(new SaleItemRequest(id, 1)), seller.getUsername());
        jdbc.update("UPDATE sales SET sale_date = ? WHERE id = ?", Timestamp.valueOf(date), sale.id());
        return sale.id();
    }
}
