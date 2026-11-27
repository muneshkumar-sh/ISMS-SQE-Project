package com.isms.backend.product.stock.dto;

import java.time.LocalDateTime;

import com.isms.backend.product.stock.StockMovementType;

public record StockMovementResponse(
        Long id,
        Long productId,
        StockMovementType movementType,
        Integer quantityChange,
        Integer previousQuantity,
        Integer newQuantity,
        String reason,
        LocalDateTime createdAt
        ) {

}
