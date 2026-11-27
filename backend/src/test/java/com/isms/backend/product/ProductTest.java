package com.isms.backend.product;

import java.time.LocalDateTime;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import org.junit.jupiter.api.Test;

class ProductTest {

    @Test
    void shouldSetCreationAndUpdateTimestampsWhenCreated() {

        // Arrange
        Product product = new Product();

        // Act
        product.onCreate();

        // Assert
        assertNotNull(product.getCreatedAt());
        assertNotNull(product.getUpdatedAt());

        assertEquals(product.getCreatedAt(), product.getUpdatedAt());
    }

    @Test
    void shouldUpdateTimestampWhenProductIsUpdated()
            throws InterruptedException {

        // Arrange
        Product product = new Product();
        product.onCreate();

        LocalDateTime previousUpdatedAt = product.getUpdatedAt();

        // Ensure the clock advances before updating.
        Thread.sleep(10);

        // Act
        product.onUpdate();

        // Assert
        assertTrue(product.getUpdatedAt().isAfter(previousUpdatedAt));
    }

    @Test
    void shouldInitializeDefaultStockValues() {

        // Arrange
        Product product = new Product();

        // Assert
        assertEquals(0, product.getQuantity());
        assertEquals(5, product.getLowStockThreshold());
    }
}
