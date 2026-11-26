package com.isms.backend.dashboard.dto;

import java.math.BigDecimal;

public record DashboardResponse(

    Long totalSales,
    BigDecimal totalRevenue,
    Long todaySales,
    BigDecimal todayRevenue

) {
}