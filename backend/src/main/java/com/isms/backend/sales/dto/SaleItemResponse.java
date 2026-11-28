package com.isms.backend.sales.dto;

import java.math.BigDecimal;

public record SaleItemResponse(

    Long id,
    Long productId,
    Integer quantity,
    BigDecimal unitPrice,
    BigDecimal subtotal

) {
}