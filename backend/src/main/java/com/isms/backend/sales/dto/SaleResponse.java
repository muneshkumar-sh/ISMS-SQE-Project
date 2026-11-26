package com.isms.backend.sales.dto;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

public record SaleResponse(

    Long id,
    BigDecimal totalAmount,
    LocalDateTime saleDate,
    Long soldBy,
    List<SaleItemResponse> items

) {
}