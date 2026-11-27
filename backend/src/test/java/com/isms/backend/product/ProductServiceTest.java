package com.isms.backend.product;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import static org.mockito.ArgumentMatchers.any;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import org.mockito.junit.jupiter.MockitoExtension;

import com.isms.backend.product.dto.CreateProductRequest;
import com.isms.backend.product.dto.UpdateProductRequest;
import com.isms.backend.product.exception.DuplicateSkuException;
import com.isms.backend.product.exception.ProductHasStockHistoryException;
import com.isms.backend.product.exception.ProductNotFoundException;
import com.isms.backend.product.stock.StockMovementRepository;

@ExtendWith(MockitoExtension.class)
class ProductServiceTest {

    @Mock
    private ProductRepository productRepository;
    @Mock
    private StockMovementRepository stockMovementRepository;

    @InjectMocks
    private ProductService productService;

    @Test
    void shouldCreateProductSuccessfully() {

        CreateProductRequest request = new CreateProductRequest();
        request.setSku("SKU-101");
        request.setName("Test Product");
        request.setDescription("Product for unit testing");
        request.setPrice(new BigDecimal("100.00"));
        request.setQuantity(10);
        request.setLowStockThreshold(5);

        when(productRepository.existsBySku("SKU-101"))
                .thenReturn(false);

        when(productRepository.save(any(Product.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        Product createdProduct = productService.createProduct(request);

        assertEquals("SKU-101", createdProduct.getSku());
        assertEquals("Test Product", createdProduct.getName());
        assertEquals(new BigDecimal("100.00"), createdProduct.getPrice());
        assertEquals(10, createdProduct.getQuantity());

        verify(productRepository).save(any(Product.class));
    }

    @Test
    void shouldRejectProductWithDuplicateSku() {

        CreateProductRequest request = new CreateProductRequest();
        request.setSku("SKU-101");
        request.setName("Another Product");
        request.setPrice(new BigDecimal("200.00"));

        when(productRepository.existsBySku("SKU-101"))
                .thenReturn(true);

        assertThrows(
                DuplicateSkuException.class,
                () -> productService.createProduct(request)
        );

        verify(productRepository, never()).save(any(Product.class));
    }

    @Test
    void shouldReturnAllProducts() {

        Product firstProduct = new Product();
        firstProduct.setSku("SKU-101");
        firstProduct.setName("Keyboard");
        firstProduct.setPrice(new BigDecimal("1000.00"));

        Product secondProduct = new Product();
        secondProduct.setSku("SKU-102");
        secondProduct.setName("Mouse");
        secondProduct.setPrice(new BigDecimal("500.00"));

        when(productRepository.findAll())
                .thenReturn(List.of(firstProduct, secondProduct));

        List<Product> products = productService.getAllProducts();

        assertEquals(2, products.size());
        assertEquals("Keyboard", products.get(0).getName());
        assertEquals("Mouse", products.get(1).getName());

        verify(productRepository).findAll();
    }

    @Test
    void shouldReturnProductById() {

        Product product = new Product();
        product.setSku("SKU-101");
        product.setName("Keyboard");
        product.setPrice(new BigDecimal("1000.00"));

        when(productRepository.findById(1L))
                .thenReturn(Optional.of(product));

        Optional<Product> result = productService.getProductById(1L);

        assertTrue(result.isPresent());
        assertEquals("Keyboard", result.get().getName());

        verify(productRepository).findById(1L);
    }

    @Test
    void shouldReturnEmptyWhenProductDoesNotExist() {

        when(productRepository.findById(999L))
                .thenReturn(Optional.empty());

        Optional<Product> result = productService.getProductById(999L);

        assertTrue(result.isEmpty());

        verify(productRepository).findById(999L);
    }

    @Test
    void shouldUpdateProductWithoutChangingQuantity() {

        Product existingProduct = new Product();
        existingProduct.setSku("SKU-101");
        existingProduct.setName("Old Keyboard");
        existingProduct.setPrice(new BigDecimal("1000.00"));
        existingProduct.setQuantity(5);
        existingProduct.setLowStockThreshold(2);

        UpdateProductRequest request = new UpdateProductRequest();
        request.setSku("SKU-101");
        request.setName("Updated Keyboard");
        request.setDescription("Updated product description");
        request.setPrice(new BigDecimal("1500.00"));
        request.setLowStockThreshold(3);

        when(productRepository.findById(1L))
                .thenReturn(Optional.of(existingProduct));

        when(productRepository.existsBySkuAndIdNot("SKU-101", 1L))
                .thenReturn(false);

        when(productRepository.save(any(Product.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        Product updatedProduct = productService.updateProduct(1L, request);

        assertEquals("Updated Keyboard", updatedProduct.getName());
        assertEquals(new BigDecimal("1500.00"), updatedProduct.getPrice());
        assertEquals(5, updatedProduct.getQuantity());

        verify(productRepository).save(existingProduct);
    }

    @Test
    void shouldThrowExceptionWhenUpdatingProductWithAnotherProductsSku() {

        Product existingProduct = new Product();
        existingProduct.setSku("SKU-101");
        existingProduct.setName("Keyboard");
        existingProduct.setPrice(new BigDecimal("1000.00"));
        existingProduct.setQuantity(5);
        existingProduct.setLowStockThreshold(2);

        UpdateProductRequest request = new UpdateProductRequest();
        request.setSku("SKU-102");
        request.setName("Updated Keyboard");
        request.setPrice(new BigDecimal("1500.00"));
        request.setLowStockThreshold(3);

        when(productRepository.findById(1L))
                .thenReturn(Optional.of(existingProduct));

        when(productRepository.existsBySkuAndIdNot("SKU-102", 1L))
                .thenReturn(true);

        assertThrows(
                DuplicateSkuException.class,
                () -> productService.updateProduct(1L, request)
        );

        verify(productRepository, never()).save(any(Product.class));
    }

    @Test
    void shouldThrowExceptionWhenUpdatingNonExistingProduct() {

        UpdateProductRequest request = new UpdateProductRequest();
        request.setSku("SKU-999");
        request.setName("New Product");
        request.setPrice(new BigDecimal("500.00"));
        request.setLowStockThreshold(2);

        when(productRepository.findById(999L))
                .thenReturn(Optional.empty());

        assertThrows(
                ProductNotFoundException.class,
                () -> productService.updateProduct(999L, request)
        );

        verify(productRepository, never()).save(any(Product.class));
    }

    @Test
    void shouldDeleteProductSuccessfully() {
        Product product = new Product();
        product.setSku("SKU-101");
        product.setName("Keyboard");
        product.setPrice(new BigDecimal("1000.00"));

        when(productRepository.findById(1L))
                .thenReturn(Optional.of(product));
        when(stockMovementRepository.existsByProductId(1L))
                .thenReturn(false);

        productService.deleteProduct(1L);

        verify(productRepository).delete(product);
    }

    @Test
    void shouldThrowExceptionWhenDeletingNonExistingProduct() {

        when(productRepository.findById(999L))
                .thenReturn(Optional.empty());

        assertThrows(
                ProductNotFoundException.class,
                () -> productService.deleteProduct(999L)
        );

        verify(productRepository, never()).delete(any(Product.class));
    }

    @Test
    void shouldPreventDeletingProductWithStockHistory() {
        Product product = new Product();
        product.setSku("SKU-101");
        product.setName("Keyboard");
        product.setPrice(new BigDecimal("1000.00"));

        when(productRepository.findById(1L))
                .thenReturn(Optional.of(product));
        when(stockMovementRepository.existsByProductId(1L))
                .thenReturn(true);

        assertThrows(
                ProductHasStockHistoryException.class,
                () -> productService.deleteProduct(1L)
        );

        verify(productRepository, never()).delete(any(Product.class));
    }
}
