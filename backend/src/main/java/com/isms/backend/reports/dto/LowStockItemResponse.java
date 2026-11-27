package com.isms.backend.reports.dto;

// Operational stock information only; no revenue or valuation fields.
public record LowStockItemResponse(Long productId, String sku, String name,
        Integer quantity, Integer lowStockThreshold) {}
