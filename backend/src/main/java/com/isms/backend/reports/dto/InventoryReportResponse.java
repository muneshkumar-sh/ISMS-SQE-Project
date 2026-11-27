package com.isms.backend.reports.dto;

import java.math.BigDecimal;
import java.util.List;

public record InventoryReportResponse(long totalProducts, long totalUnits,
        long lowStockProducts, long outOfStockProducts, BigDecimal inventoryValue,
        List<InventoryItemResponse> products) {}
