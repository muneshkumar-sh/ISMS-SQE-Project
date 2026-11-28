package com.isms.backend.sales;

import java.util.List;
import java.net.URI;
import java.security.Principal;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import com.isms.backend.sales.dto.CreateSaleRequest;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.isms.backend.sales.dto.SaleResponse;

@RestController
@RequestMapping("/api/sales")
public class SaleController {

    private final SaleService saleService;

    public SaleController(SaleService saleService) {
        this.saleService = saleService;
    }

    @PostMapping
    public ResponseEntity<SaleResponse> createSale(
            @Valid @RequestBody CreateSaleRequest request, Principal principal) {
        SaleResponse sale = saleService.createSale(request, principal.getName());
        return ResponseEntity.created(URI.create("/api/sales/" + sale.id())).body(sale);
    }

    @GetMapping
    public ResponseEntity<List<SaleResponse>> getAllSales(Principal principal) {
        return ResponseEntity.ok(saleService.getAllSales(principal.getName()));
    }

    @GetMapping("/my")
    public ResponseEntity<List<SaleResponse>> getMySales(Principal principal) {
        return ResponseEntity.ok(saleService.getMySales(principal.getName()));
    }

    @GetMapping("/my/{id}")
    public ResponseEntity<SaleResponse> getMySaleById(@PathVariable Long id, Principal principal) {
        return ResponseEntity.ok(saleService.getMySaleById(id, principal.getName()));
    }

    @GetMapping("/{id}")
    public ResponseEntity<SaleResponse> getSaleById(
            @PathVariable Long id, Principal principal) {

        return ResponseEntity.ok(saleService.getSaleById(id, principal.getName()));
    }
}