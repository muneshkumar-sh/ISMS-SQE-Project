package com.isms.backend.product.stock;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.mock;

import java.time.LocalDateTime;

import org.junit.jupiter.api.Test;

import com.isms.backend.product.Product;

class StockMovementTest {

    @Test
    void shouldSetAndGetStockMovementFields() {
        Product product = mock(Product.class);

        StockMovement movement = new StockMovement();
        movement.setProduct(product);
        movement.setMovementType(StockMovementType.STOCK_IN);
        movement.setQuantityChange(10);
        movement.setPreviousQuantity(20);
        movement.setNewQuantity(30);
        movement.setReason("New stock received");

        assertEquals(product, movement.getProduct());
        assertEquals(StockMovementType.STOCK_IN, movement.getMovementType());
        assertEquals(10, movement.getQuantityChange());
        assertEquals(20, movement.getPreviousQuantity());
        assertEquals(30, movement.getNewQuantity());
        assertEquals("New stock received", movement.getReason());
    }

    @Test
    void shouldSetCreatedAtBeforePersisting() {
        StockMovement movement = new StockMovement();

        assertNull(movement.getCreatedAt());

        movement.onCreate();

        assertNotNull(movement.getCreatedAt());
        assertTrue(
            !movement.getCreatedAt().isAfter(LocalDateTime.now())
        );
    }
}