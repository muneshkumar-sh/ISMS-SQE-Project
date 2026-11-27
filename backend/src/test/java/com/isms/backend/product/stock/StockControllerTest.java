package com.isms.backend.product.stock;

import java.util.List;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import com.isms.backend.product.exception.ProductExceptionHandler;
import com.isms.backend.product.stock.dto.StockMovementResponse;

@ExtendWith(MockitoExtension.class)
class StockControllerTest {

    @Mock
    private StockService stockService;

    @InjectMocks
    private StockController stockController;

    private MockMvc mockMvc;

    private static final Long PRODUCT_ID = 1L;

    @BeforeEach
    void setUp() {
        mockMvc = MockMvcBuilders
                .standaloneSetup(stockController)
                .setControllerAdvice(new ProductExceptionHandler())
                .build();
    }

    @Test
    void shouldRecordStockIn() throws Exception {

        mockMvc.perform(post(
                "/api/products/{productId}/stock/in",
                PRODUCT_ID
        )
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                        {
                            "quantityChange": 10,
                            "reason": "Initial stock received"
                        }
                        """))
                .andExpect(status().isCreated());

        verify(stockService).stockIn(
                PRODUCT_ID,
                10,
                "Initial stock received"
        );
    }

    @Test
    void shouldRecordStockOut() throws Exception {

        mockMvc.perform(post(
                "/api/products/{productId}/stock/out",
                PRODUCT_ID
        )
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                        {
                            "quantityChange": 5,
                            "reason": "Product sold"
                        }
                        """))
                .andExpect(status().isCreated());

        verify(stockService).stockOut(
                PRODUCT_ID,
                5,
                "Product sold"
        );
    }

    @Test
    void shouldAdjustStock() throws Exception {

        mockMvc.perform(post(
                "/api/products/{productId}/stock/adjust",
                PRODUCT_ID
        )
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                        {
                            "quantityChange": -2,
                            "reason": "Damaged stock correction"
                        }
                        """))
                .andExpect(status().isCreated());

        verify(stockService).adjustStock(
                PRODUCT_ID,
                -2,
                "Damaged stock correction"
        );
    }

    @Test
    void shouldRetrieveStockMovements() throws Exception {

        StockMovementResponse movement = new StockMovementResponse(
                10L,
                PRODUCT_ID,
                StockMovementType.STOCK_OUT,
                -3,
                10,
                7,
                "Manual stock-out testing",
                null
        );

        when(stockService.getStockMovements(PRODUCT_ID))
                .thenReturn(List.of(movement));

        mockMvc.perform(get(
                "/api/products/{productId}/stock/movements",
                PRODUCT_ID
        ))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].id").value(10))
                .andExpect(jsonPath("$[0].productId").value(1))
                .andExpect(jsonPath("$[0].movementType").value("STOCK_OUT"))
                .andExpect(jsonPath("$[0].quantityChange").value(-3))
                .andExpect(jsonPath("$[0].previousQuantity").value(10))
                .andExpect(jsonPath("$[0].newQuantity").value(7))
                .andExpect(jsonPath("$[0].reason")
                        .value("Manual stock-out testing"));

        verify(stockService).getStockMovements(PRODUCT_ID);
    }

    @Test
    void shouldReturnBadRequestWhenStockIsInsufficient() throws Exception {

        when(stockService.stockOut(
                PRODUCT_ID,
                15,
                "Product sold"
        )).thenThrow(new IllegalArgumentException(
                "Insufficient stock. Available quantity: 10"
        ));

        mockMvc.perform(post(
                "/api/products/{productId}/stock/out",
                PRODUCT_ID
        )
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                    {
                        "quantityChange": 15,
                        "reason": "Product sold"
                    }
                    """))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message")
                        .value("Insufficient stock. Available quantity: 10"));

        verify(stockService).stockOut(
                PRODUCT_ID,
                15,
                "Product sold"
        );
    }
}
