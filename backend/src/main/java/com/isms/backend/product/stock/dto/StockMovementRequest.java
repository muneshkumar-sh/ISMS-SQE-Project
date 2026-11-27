package com.isms.backend.product.stock.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public class StockMovementRequest {

    @NotNull(message = "Quantity change is required.")
    private Integer quantityChange;

    @NotBlank(message = "Reason is required.")
    @Size(max = 255, message = "Reason must not exceed 255 characters.")
    private String reason;

    public Integer getQuantityChange() {
        return quantityChange;
    }

    public void setQuantityChange(Integer quantityChange) {
        this.quantityChange = quantityChange;
    }

    public String getReason() {
        return reason;
    }

    public void setReason(String reason) {
        this.reason = reason;
    }

}
