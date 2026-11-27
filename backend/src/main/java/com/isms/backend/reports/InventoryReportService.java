package com.isms.backend.reports;

import java.math.BigDecimal;
import java.util.List;
import com.isms.backend.reports.dto.LowStockItemResponse;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.data.domain.Sort;
import com.isms.backend.product.ProductRepository;
import com.isms.backend.reports.dto.InventoryItemResponse;
import com.isms.backend.reports.dto.InventoryReportResponse;

@Service
@Transactional(readOnly = true)
public class InventoryReportService {
    private final ProductRepository productRepository;

    public InventoryReportService(ProductRepository productRepository) {
        this.productRepository = productRepository;
    }

    public List<LowStockItemResponse> getLowStockProducts() {
        return getInventoryReport().products().stream()
                .filter(InventoryItemResponse::lowStock)
                .map(p -> new LowStockItemResponse(p.productId(), p.sku(), p.name(),
                        p.quantity(), p.lowStockThreshold()))
                .toList();
    }

    public InventoryReportResponse getInventoryReport() {
        var products = productRepository.findAll(Sort.by("id")).stream()
                .map(p -> new InventoryItemResponse(p.getId(), p.getSku(), p.getName(),
                        p.getPrice(), p.getQuantity(), p.getLowStockThreshold(),
                        p.getQuantity() <= p.getLowStockThreshold(),
                        p.getPrice().multiply(BigDecimal.valueOf(p.getQuantity()))))
                .toList();
        long units = products.stream().mapToLong(InventoryItemResponse::quantity).sum();
        long low = products.stream().filter(InventoryItemResponse::lowStock).count();
        long out = products.stream().filter(p -> p.quantity() == 0).count();
        BigDecimal value = products.stream().map(InventoryItemResponse::inventoryValue)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        return new InventoryReportResponse(products.size(), units, low, out, value, products);
    }
}
