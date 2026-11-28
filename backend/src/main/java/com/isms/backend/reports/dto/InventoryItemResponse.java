package com.isms.backend.reports.dto;

import java.math.BigDecimal;

public record InventoryItemResponse(Long productId, String sku, String name,
        BigDecimal unitPrice, Integer quantity, Integer lowStockThreshold,
        boolean lowStock, BigDecimal inventoryValue) {}
