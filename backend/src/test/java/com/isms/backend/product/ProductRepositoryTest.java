package com.isms.backend.product;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.transaction.annotation.Transactional;

@SpringBootTest
@Transactional
class ProductRepositoryTest {

    @Autowired
    private ProductRepository productRepository;

    @Test
    void shouldPersistAndRetrieveProduct() {
        Product product = createProduct("REPO-101", "Repository Test Product");

        Product savedProduct = productRepository.saveAndFlush(product);

        Product retrievedProduct = productRepository.findById(savedProduct.getId())
                .orElseThrow();

        assertNotNull(retrievedProduct.getId());
        assertEquals("REPO-101", retrievedProduct.getSku());
        assertEquals("Repository Test Product", retrievedProduct.getName());
        assertEquals(new BigDecimal("1250.00"), retrievedProduct.getPrice());
        assertEquals(12, retrievedProduct.getQuantity());
        assertNotNull(retrievedProduct.getCreatedAt());
        assertNotNull(retrievedProduct.getUpdatedAt());
    }

    @Test
    void shouldFindAllPersistedProducts() {
        productRepository.saveAndFlush(createProduct("REPO-102", "First Repository Product"));
        productRepository.saveAndFlush(createProduct("REPO-103", "Second Repository Product"));

        assertTrue(productRepository.findAll().stream()
                .anyMatch(product -> "REPO-102".equals(product.getSku())));
        assertTrue(productRepository.findAll().stream()
                .anyMatch(product -> "REPO-103".equals(product.getSku())));
    }

    @Test
    void shouldCheckWhetherSkuExists() {
        productRepository.saveAndFlush(createProduct("REPO-104", "SKU Existence Product"));

        assertTrue(productRepository.existsBySku("REPO-104"));
        assertFalse(productRepository.existsBySku("UNKNOWN-SKU"));
    }

    @Test
    void shouldCheckWhetherSkuBelongsToAnotherProduct() {
        Product firstProduct = productRepository.saveAndFlush(
                createProduct("REPO-105", "First SKU Product"));

        Product secondProduct = productRepository.saveAndFlush(
                createProduct("REPO-106", "Second SKU Product"));

        // The second product's SKU belongs to a different product.
        assertTrue(productRepository.existsBySkuAndIdNot(
                secondProduct.getSku(), firstProduct.getId()));

        // The first product's own SKU should not count when its ID is excluded.
        assertFalse(productRepository.existsBySkuAndIdNot(
                firstProduct.getSku(), firstProduct.getId()));

        assertFalse(productRepository.existsBySkuAndIdNot(
                "UNKNOWN-SKU", firstProduct.getId()));
    }

    @Test
    void shouldRejectDuplicateSkuAtDatabaseLevel() {
        productRepository.saveAndFlush(createProduct("REPO-107", "Original SKU Product"));

        Product duplicateProduct = createProduct("REPO-107", "Duplicate SKU Product");

        assertThrows(DataIntegrityViolationException.class,
                () -> productRepository.saveAndFlush(duplicateProduct));
    }

    private Product createProduct(String sku, String name) {
        Product product = new Product();
        product.setSku(sku);
        product.setName(name);
        product.setDescription("Created by ProductRepositoryTest");
        product.setPrice(new BigDecimal("1250.00"));
        product.setQuantity(12);
        product.setLowStockThreshold(3);
        return product;
    }
}
