package com.isms.backend.sales;

import java.util.List;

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

    @InjectMocks
    private SaleService saleService;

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