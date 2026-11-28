package com.isms.backend.sales.dto;

import java.util.List;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;

public record CreateSaleRequest(

    @NotEmpty(message = "At least one sale item is required")
    List<@NotNull @Valid SaleItemRequest> items

) {
}