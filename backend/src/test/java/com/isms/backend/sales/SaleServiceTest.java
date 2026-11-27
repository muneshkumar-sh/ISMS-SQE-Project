package com.isms.backend.sales;

import java.util.List;
import java.util.Optional;
import java.math.BigDecimal;
import com.isms.backend.product.Product;
import com.isms.backend.product.ProductRepository;
import com.isms.backend.product.stock.StockService;
import com.isms.backend.user.User;
import com.isms.backend.user.UserRepository;
import com.isms.backend.sales.dto.CreateSaleRequest;
import com.isms.backend.sales.dto.SaleItemRequest;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class SaleServiceTest {

    @Mock
    private SaleRepository saleRepository;

    @Mock
    private SaleItemRepository saleItemRepository;

    @Mock private ProductRepository productRepository;
    @Mock private StockService stockService;
    @Mock private UserRepository userRepository;

    @InjectMocks
    private SaleService saleService;

    private void activeSeller() {
        User seller = mock(User.class);
        when(seller.isActive()).thenReturn(true);
        when(userRepository.findByUsernameForUpdate("seller")).thenReturn(Optional.of(seller));
    }

    @Test
    void shouldRejectInsufficientCombinedQuantityWithoutWrites() {
        activeSeller();
        Product product = mock(Product.class);
        when(product.getQuantity()).thenReturn(5);
        when(productRepository.findByIdForUpdate(1L)).thenReturn(Optional.of(product));
        var request = new CreateSaleRequest(List.of(new SaleItemRequest(1L, 3),
                new SaleItemRequest(1L, 3)));
        var ex = assertThrows(ResponseStatusException.class, () -> saleService.createSale(request, "seller"));
        assertEquals(HttpStatus.CONFLICT, ex.getStatusCode());
        verifyNoInteractions(saleRepository, saleItemRepository, stockService);
    }

    @Test
    void shouldRejectUnknownProductWithoutWrites() {
        activeSeller();
        when(productRepository.findByIdForUpdate(99L)).thenReturn(Optional.empty());
        var ex = assertThrows(ResponseStatusException.class, () -> saleService.createSale(
                new CreateSaleRequest(List.of(new SaleItemRequest(99L, 1))), "seller"));
        assertEquals(HttpStatus.NOT_FOUND, ex.getStatusCode());
        verifyNoInteractions(saleRepository, saleItemRepository, stockService);
    }

    @Test
    void shouldRejectInactiveSeller() {
        when(userRepository.findByUsernameForUpdate("seller")).thenReturn(Optional.empty());
        var ex = assertThrows(ResponseStatusException.class, () -> saleService.createSale(
                new CreateSaleRequest(List.of(new SaleItemRequest(1L, 1))), "seller"));
        assertEquals(HttpStatus.FORBIDDEN, ex.getStatusCode());
        verifyNoInteractions(productRepository, saleRepository, saleItemRepository, stockService);
    }

    @Test
    void shouldReturnEmptyListWhenNoSalesExist() {

        when(saleRepository.findAll())
                .thenReturn(List.of());

        var result = saleService.getAllSales();

        assertNotNull(result);
        assertTrue(result.isEmpty());

        verify(saleRepository).findAll();
        verifyNoInteractions(saleItemRepository);
    }

    @Test
    void shouldThrowNotFoundWhenSaleDoesNotExist() {

        when(saleRepository.findById(999L))
                .thenReturn(java.util.Optional.empty());

        ResponseStatusException exception = assertThrows(
                ResponseStatusException.class,
                () -> saleService.getSaleById(999L)
        );

        assertEquals(
                HttpStatus.NOT_FOUND,
                exception.getStatusCode()
        );

        verify(saleRepository).findById(999L);
        verifyNoInteractions(saleItemRepository);
    }
}