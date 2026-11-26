package com.isms.backend.product.stock;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import com.isms.backend.product.stock.dto.StockMovementRequest;
import com.isms.backend.product.stock.dto.StockMovementResponse;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/products/{productId}/stock")
public class StockController {

    private final StockService stockService;

    public StockController(StockService stockService) {
        this.stockService = stockService;
    }

    @PostMapping("/in")
    @ResponseStatus(HttpStatus.CREATED)
    public StockMovement stockIn(
            @PathVariable Long productId,
            @Valid @RequestBody StockMovementRequest request) {

        return stockService.stockIn(
                productId,
                request.getQuantityChange(),
                request.getReason()
        );
    }

    @PostMapping("/out")
    @ResponseStatus(HttpStatus.CREATED)
    public StockMovement stockOut(
            @PathVariable Long productId,
            @Valid @RequestBody StockMovementRequest request) {

        return stockService.stockOut(
                productId,
                request.getQuantityChange(),
                request.getReason()
        );
    }

    @PostMapping("/adjust")
    @ResponseStatus(HttpStatus.CREATED)
    public StockMovement adjustStock(
            @PathVariable Long productId,
            @Valid @RequestBody StockMovementRequest request) {

        return stockService.adjustStock(
                productId,
                request.getQuantityChange(),
                request.getReason()
        );
    }

    @GetMapping("/movements")
    public List<StockMovementResponse> getStockMovements(
            @PathVariable Long productId) {

        return stockService.getStockMovements(productId);
    }
}
