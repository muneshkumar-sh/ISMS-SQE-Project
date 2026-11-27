package com.isms.backend.product.stock;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import static org.mockito.ArgumentMatchers.any;
import org.mockito.Mock;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;
import org.mockito.junit.jupiter.MockitoExtension;

import com.isms.backend.product.Product;
import com.isms.backend.product.ProductRepository;
import com.isms.backend.product.exception.ProductNotFoundException;
import com.isms.backend.product.stock.dto.StockMovementResponse;

@ExtendWith(MockitoExtension.class)
class StockServiceTest {

    @Mock
    private ProductRepository productRepository;

    @Mock
    private StockMovementRepository stockMovementRepository;

    private static final Long PRODUCT_ID = 1L;
    private StockService stockService;

    @Test
    void shouldStockInSuccessfully() {

        Product product = org.mockito.Mockito.mock(Product.class);

        when(product.getQuantity()).thenReturn(50);
        when(productRepository.findByIdForUpdate(1L))
                .thenReturn(Optional.of(product));

        when(stockMovementRepository.save(any(StockMovement.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        StockMovement movement = stockService.stockIn(
                1L, 20, "New stock received"
        );

        assertEquals(70, movement.getNewQuantity());
        assertEquals(50, movement.getPreviousQuantity());
        assertEquals(20, movement.getQuantityChange());
        assertEquals(StockMovementType.STOCK_IN, movement.getMovementType());

        verify(product).setQuantity(70);
        verify(productRepository).save(product);
        verify(stockMovementRepository).save(any(StockMovement.class));
    }

    @Test
    void shouldStockOutSuccessfully() {

        Product product = org.mockito.Mockito.mock(Product.class);

        when(product.getQuantity()).thenReturn(50);
        when(productRepository.findByIdForUpdate(1L))
                .thenReturn(Optional.of(product));

        when(stockMovementRepository.save(any(StockMovement.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        StockMovement movement = stockService.stockOut(
                1L, 10, "Customer purchase"
        );

        assertEquals(40, movement.getNewQuantity());
        assertEquals(50, movement.getPreviousQuantity());
        assertEquals(-10, movement.getQuantityChange());
        assertEquals(StockMovementType.STOCK_OUT, movement.getMovementType());

        verify(product).setQuantity(40);
        verify(productRepository).save(product);
        verify(stockMovementRepository).save(any(StockMovement.class));
    }

    @Test
    void shouldApplyPositiveAdjustmentSuccessfully() {

        Product product = org.mockito.Mockito.mock(Product.class);

        when(product.getQuantity()).thenReturn(50);
        when(productRepository.findByIdForUpdate(1L))
                .thenReturn(Optional.of(product));

        when(stockMovementRepository.save(any(StockMovement.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        StockMovement movement = stockService.adjustStock(
                1L, 5, "Physical stock correction"
        );

        assertEquals(55, movement.getNewQuantity());
        assertEquals(5, movement.getQuantityChange());
        assertEquals(StockMovementType.ADJUSTMENT, movement.getMovementType());

        verify(product).setQuantity(55);
    }

    @Test
    void shouldApplyNegativeAdjustmentSuccessfully() {

        Product product = org.mockito.Mockito.mock(Product.class);

        when(product.getQuantity()).thenReturn(50);
        when(productRepository.findByIdForUpdate(1L))
                .thenReturn(Optional.of(product));

        when(stockMovementRepository.save(any(StockMovement.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        StockMovement movement = stockService.adjustStock(
                1L, -5, "Damaged stock correction"
        );

        assertEquals(45, movement.getNewQuantity());
        assertEquals(-5, movement.getQuantityChange());

        verify(product).setQuantity(45);
    }

    @Test
    void shouldRejectStockOutWhenInsufficientStock() {

        Product product = org.mockito.Mockito.mock(Product.class);

        when(product.getQuantity()).thenReturn(5);
        when(productRepository.findByIdForUpdate(1L))
                .thenReturn(Optional.of(product));

        assertThrows(
                IllegalArgumentException.class,
                () -> stockService.stockOut(1L, 10, "Customer purchase")
        );

        verify(productRepository, never()).save(any(Product.class));
        verify(stockMovementRepository, never()).save(any(StockMovement.class));
    }

    @Test
    void shouldRejectZeroOrNegativeStockInQuantity() {

        assertThrows(
                IllegalArgumentException.class,
                () -> stockService.stockIn(1L, 0, "New stock")
        );

        assertThrows(
                IllegalArgumentException.class,
                () -> stockService.stockIn(1L, -5, "New stock")
        );

        verify(productRepository, never()).findByIdForUpdate(any());
    }

    @Test
    void shouldRejectZeroAdjustment() {

        assertThrows(
                IllegalArgumentException.class,
                () -> stockService.adjustStock(1L, 0, "Correction")
        );

        verify(productRepository, never()).findByIdForUpdate(any());
    }

    @Test
    void shouldRejectBlankReason() {

        assertThrows(
                IllegalArgumentException.class,
                () -> stockService.stockIn(1L, 10, " ")
        );

        verify(productRepository, never()).findByIdForUpdate(any());
    }

    @Test
    void shouldThrowExceptionWhenProductDoesNotExist() {

        when(productRepository.findByIdForUpdate(999L))
                .thenReturn(Optional.empty());

        assertThrows(
                ProductNotFoundException.class,
                () -> stockService.stockIn(999L, 10, "New stock")
        );

        verify(productRepository, never()).save(any(Product.class));
        verify(stockMovementRepository, never()).save(any(StockMovement.class));
    }

    @Test
    void shouldReturnStockMovementHistory() {

        Product product = mock(Product.class);
        StockMovement movement = mock(StockMovement.class);

        when(productRepository.existsById(1L)).thenReturn(true);

        when(stockMovementRepository
                .findByProductIdOrderByCreatedAtDesc(1L))
                .thenReturn(List.of(movement));

        when(movement.getId()).thenReturn(10L);
        when(movement.getProduct()).thenReturn(product);
        when(product.getId()).thenReturn(1L);
        when(movement.getMovementType())
                .thenReturn(StockMovementType.STOCK_OUT);
        when(movement.getQuantityChange()).thenReturn(-3);
        when(movement.getPreviousQuantity()).thenReturn(10);
        when(movement.getNewQuantity()).thenReturn(7);
        when(movement.getReason()).thenReturn("Customer purchase");

        List<StockMovementResponse> movements
                = stockService.getStockMovements(1L);

        assertEquals(1, movements.size());

        StockMovementResponse response = movements.get(0);

        assertEquals(10L, response.id());
        assertEquals(1L, response.productId());
        assertEquals(StockMovementType.STOCK_OUT, response.movementType());
        assertEquals(-3, response.quantityChange());
        assertEquals(10, response.previousQuantity());
        assertEquals(7, response.newQuantity());
        assertEquals("Customer purchase", response.reason());

        verify(stockMovementRepository)
                .findByProductIdOrderByCreatedAtDesc(1L);
    }

    @Test
    void shouldThrowExceptionWhenGettingHistoryForNonExistingProduct() {

        when(productRepository.existsById(999L)).thenReturn(false);

        assertThrows(
                ProductNotFoundException.class,
                () -> stockService.getStockMovements(999L)
        );

        verify(stockMovementRepository, never())
                .findByProductIdOrderByCreatedAtDesc(999L);
    }

    @Test
    void shouldRejectStockInWhenQuantityIsNull() {
        assertThrows(
                IllegalArgumentException.class,
                () -> stockService.stockIn(PRODUCT_ID, null, "Stock received")
        );

        verifyNoInteractions(productRepository, stockMovementRepository);
    }

    @Test
    void shouldRejectStockInWhenReasonIsNull() {
        assertThrows(
                IllegalArgumentException.class,
                () -> stockService.stockIn(PRODUCT_ID, 5, null)
        );

        verifyNoInteractions(productRepository, stockMovementRepository);
    }

    @Test
    void shouldRejectStockInWhenStockQuantityWouldOverflow() {
        Product product = mock(Product.class);

        when(productRepository.findByIdForUpdate(PRODUCT_ID))
                .thenReturn(Optional.of(product));

        when(product.getQuantity()).thenReturn(Integer.MAX_VALUE);

        assertThrows(
                IllegalArgumentException.class,
                () -> stockService.stockIn(PRODUCT_ID, 1, "Stock received")
        );

        verify(productRepository).findByIdForUpdate(PRODUCT_ID);
        verify(productRepository, never()).save(any(Product.class));
        verifyNoInteractions(stockMovementRepository);
    }

    @BeforeEach
    void setUp() {
        stockService = new StockService(
                productRepository,
                stockMovementRepository
        );
    }

    @Test
    void shouldRejectNullAdjustmentQuantity() {
        assertThrows(
                IllegalArgumentException.class,
                () -> stockService.adjustStock(PRODUCT_ID, null, "Stock correction")
        );

        verifyNoInteractions(productRepository, stockMovementRepository);
    }

}
