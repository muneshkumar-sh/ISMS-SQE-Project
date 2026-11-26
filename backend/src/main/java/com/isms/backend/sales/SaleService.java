package com.isms.backend.sales;

import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

import com.isms.backend.sales.dto.SaleResponse;
import com.isms.backend.sales.dto.SaleItemResponse;

@Service
@Transactional(readOnly = true)
public class SaleService {

    private final SaleRepository saleRepository;
    private final SaleItemRepository saleItemRepository;

    public SaleService(
            SaleRepository saleRepository,
            SaleItemRepository saleItemRepository) {

        this.saleRepository = saleRepository;
        this.saleItemRepository = saleItemRepository;
    }

    public List<SaleResponse> getAllSales() {
        return saleRepository.findAll()
                .stream()
                .map(this::toSaleResponse)
                .toList();
    }

    public SaleResponse getSaleById(Long id) {

        Sale sale = saleRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Sale not found with ID: " + id
                ));

        return toSaleResponse(sale);
    }

    private SaleResponse toSaleResponse(Sale sale) {

        List<SaleItemResponse> items =
                saleItemRepository.findBySaleId(sale.getId())
                        .stream()
                        .map(this::toSaleItemResponse)
                        .toList();

        return new SaleResponse(
                sale.getId(),
                sale.getTotalAmount(),
                sale.getSaleDate(),
                sale.getSoldBy(),
                items
        );
    }

    private SaleItemResponse toSaleItemResponse(SaleItem item) {

        return new SaleItemResponse(
                item.getId(),
                item.getProductId(),
                item.getQuantity(),
                item.getUnitPrice(),
                item.getSubtotal()
        );
    }
}
