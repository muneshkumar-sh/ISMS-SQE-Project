package com.isms.backend.product.stock;

import java.lang.reflect.Constructor;
import java.lang.reflect.InvocationTargetException;
import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import com.isms.backend.product.Product;
import com.isms.backend.product.ProductRepository;

@SpringBootTest
class StockMovementRepositoryTest {

    @Autowired
    private ProductRepository productRepository;

    @Autowired
    private StockMovementRepository stockMovementRepository;

    @Autowired
    private StockService stockService;

    @Test
    void shouldRetrieveStockMovementsInNewestFirstOrder()
            throws InterruptedException {

        // Arrange: Create and save a product.
        Product product = createProduct();
        product = productRepository.saveAndFlush(product);

        // Act: Record two stock movements.
        stockService.stockIn(
                product.getId(), 10, "Initial stock received"
        );

        Thread.sleep(10);

        stockService.stockOut(
                product.getId(), 3, "Product sold"
        );

        // Assert: Verify newest movement appears first.
        List<StockMovement> movements
                = stockMovementRepository
                        .findByProductIdOrderByCreatedAtDesc(product.getId());

        assertEquals(2, movements.size());

        assertEquals(
                StockMovementType.STOCK_OUT,
                movements.get(0).getMovementType()
        );
        assertEquals(-3, movements.get(0).getQuantityChange());

        assertEquals(
                StockMovementType.STOCK_IN,
                movements.get(1).getMovementType()
        );
        assertEquals(10, movements.get(1).getQuantityChange());
    }

    @Test
    void shouldReturnEmptyListWhenProductHasNoMovements() {

        // Arrange: Save a product without stock movements.
        Product product = createProduct();
        product = productRepository.saveAndFlush(product);

        // Act: Retrieve its stock movements.
        List<StockMovement> movements
                = stockMovementRepository
                        .findByProductIdOrderByCreatedAtDesc(product.getId());

        // Assert: No movements should exist.
        assertTrue(movements.isEmpty());
    }

    private Product createProduct() {

        try {
            Constructor<Product> constructor
                    = Product.class.getDeclaredConstructor();

            constructor.setAccessible(true);

            Product product = constructor.newInstance();

            product.setSku("STOCK-REPO-" + UUID.randomUUID());
            product.setName("Stock Repository Test Product");
            product.setDescription(
                    "Product for repository integration testing"
            );
            product.setPrice(new BigDecimal("100.00"));
            product.setQuantity(0);
            product.setLowStockThreshold(5);

            return product;

        } catch (NoSuchMethodException
                | InstantiationException
                | IllegalAccessException
                | InvocationTargetException exception) {

            throw new IllegalStateException(
                    "Could not create Product for repository test",
                    exception
            );
        }
    }

}
