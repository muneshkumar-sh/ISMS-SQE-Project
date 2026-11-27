package com.isms.backend.sales;

import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.transaction.PlatformTransactionManager;
import org.springframework.transaction.support.TransactionTemplate;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.http.HttpStatus;
import com.isms.backend.product.ProductRepository;
import com.isms.backend.product.ProductService;
import com.isms.backend.product.dto.CreateProductRequest;
import com.isms.backend.product.stock.StockMovementRepository;
import com.isms.backend.product.stock.StockMovementType;
import com.isms.backend.sales.dto.CreateSaleRequest;
import com.isms.backend.sales.dto.SaleItemRequest;
import com.isms.backend.user.User;
import com.isms.backend.user.Role;
import com.isms.backend.user.UserRepository;
import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
class SaleDatabaseIntegrationTest {
    @Autowired SaleService sales;
    @Autowired SaleRepository saleRepository;
    @Autowired ProductService productService;
    @Autowired ProductRepository products;
    @Autowired StockMovementRepository movements;
    @Autowired UserRepository users;
    @Autowired JdbcTemplate jdbc;
    @Autowired PlatformTransactionManager transactionManager;

    @Test
    void shouldPersistSaleAndMovementAndRejectOverselling() {
        String key = "sale_test_" + UUID.randomUUID();
        User seller = users.saveAndFlush(new User("Sale Test", key, "test-only-not-a-login-hash", Role.STAFF));
        Long productId = null;
        try {
            CreateProductRequest input = new CreateProductRequest();
            input.setSku(key);
            input.setName("Sale test product");
            input.setPrice(new BigDecimal("25.50"));
            input.setQuantity(10);
            input.setLowStockThreshold(2);
            productId = productService.createProduct(input).getId();
            final Long id = productId;
            var request = new CreateSaleRequest(List.of(new SaleItemRequest(id, 2), new SaleItemRequest(id, 3)));
            var sale = sales.createSale(request, key);
            assertNotNull(sale.id());
            assertEquals(seller.getId(), sale.soldBy());
            assertEquals(new BigDecimal("127.50"), sale.totalAmount());
            assertEquals(1, sale.items().size());
            assertEquals(5, sale.items().getFirst().quantity());
            assertEquals(5, products.findById(id).orElseThrow().getQuantity());
            var history = movements.findByProductIdOrderByCreatedAtDesc(id);
            assertEquals(1, history.size());
            assertEquals(StockMovementType.STOCK_OUT, history.getFirst().getMovementType());
            assertEquals(-5, history.getFirst().getQuantityChange());
            assertEquals(sale.id(), sales.getSaleById(sale.id()).id());

            var ex = assertThrows(ResponseStatusException.class, () -> sales.createSale(
                    new CreateSaleRequest(List.of(new SaleItemRequest(id, 6))), key));
            assertEquals(HttpStatus.CONFLICT, ex.getStatusCode());
            assertEquals(5, products.findById(id).orElseThrow().getQuantity());
            assertEquals(1, movements.findByProductIdOrderByCreatedAtDesc(id).size());

            // Force a rollback after a successful service call; all three tables must roll back.
            var tx = new TransactionTemplate(transactionManager);
            tx.executeWithoutResult(status -> {
                sales.createSale(new CreateSaleRequest(List.of(new SaleItemRequest(id, 1))), key);
                status.setRollbackOnly();
            });
            assertEquals(5, products.findById(id).orElseThrow().getQuantity());
            assertEquals(1, movements.findByProductIdOrderByCreatedAtDesc(id).size());
            assertEquals(1L, jdbc.queryForObject("SELECT COUNT(*) FROM sales WHERE sold_by = ?", Long.class, seller.getId()));
            assertEquals(1L, jdbc.queryForObject("SELECT COUNT(*) FROM sale_items WHERE product_id = ?", Long.class, id));
        } finally {
            jdbc.update("DELETE FROM sale_items WHERE sale_id IN (SELECT id FROM sales WHERE sold_by = ?)", seller.getId());
            jdbc.update("DELETE FROM sales WHERE sold_by = ?", seller.getId());
            if (productId != null) {
                jdbc.update("DELETE FROM stock_movements WHERE product_id = ?", productId);
                products.deleteById(productId);
            }
            users.deleteById(seller.getId());
        }
    }
}
