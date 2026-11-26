package com.isms.backend.product.stock;

import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.isms.backend.product.Product;
import com.isms.backend.product.ProductRepository;
import com.isms.backend.product.exception.ProductNotFoundException;
import com.isms.backend.product.stock.dto.StockMovementResponse;

@Service
public class StockService {

    private final ProductRepository productRepository;
    private final StockMovementRepository stockMovementRepository;

    public StockService(
            ProductRepository productRepository,
            StockMovementRepository stockMovementRepository) {

        this.productRepository = productRepository;
        this.stockMovementRepository = stockMovementRepository;
    }

    @Transactional
    public StockMovement stockIn(
            Long productId,
            Integer quantity,
            String reason) {

        validateQuantity(quantity);
        validateReason(reason);

        return updateStock(
                productId,
                quantity,
                StockMovementType.STOCK_IN,
                reason
        );
    }

    @Transactional
    public StockMovement stockOut(
            Long productId,
            Integer quantity,
            String reason) {

        validateQuantity(quantity);
        validateReason(reason);

        return updateStock(
                productId,
                -quantity,
                StockMovementType.STOCK_OUT,
                reason
        );
    }

    @Transactional
    public StockMovement adjustStock(
            Long productId,
            Integer quantityChange,
            String reason) {

        if (quantityChange == null || quantityChange == 0) {
            throw new IllegalArgumentException(
                    "Adjustment quantity must not be zero."
            );
        }

        validateReason(reason);

        return updateStock(
                productId,
                quantityChange,
                StockMovementType.ADJUSTMENT,
                reason
        );
    }


    @Transactional(readOnly = true)
    public List<StockMovementResponse> getStockMovements(Long productId) {

        if (!productRepository.existsById(productId)) {
            throw new ProductNotFoundException(productId);
        }

        return stockMovementRepository
                .findByProductIdOrderByCreatedAtDesc(productId)
                .stream()
                .map(movement -> new StockMovementResponse(
                        movement.getId(),
                        movement.getProduct().getId(),
                        movement.getMovementType(),
                        movement.getQuantityChange(),
                        movement.getPreviousQuantity(),
                        movement.getNewQuantity(),
                        movement.getReason(),
                        movement.getCreatedAt()
                ))
                .toList();
    }

    private StockMovement updateStock(
            Long productId,
            Integer quantityChange,
            StockMovementType movementType,
            String reason) {

        Product product = productRepository
                .findByIdForUpdate(productId)
                .orElseThrow(() -> new ProductNotFoundException(productId));

        int previousQuantity = product.getQuantity();
        int newQuantity;

        try {
            newQuantity = Math.addExact(
                    previousQuantity,
                    quantityChange
            );
        } catch (ArithmeticException exception) {
            throw new IllegalArgumentException(
                    "Stock quantity exceeds the supported limit."
            );
        }

        if (newQuantity < 0) {
            throw new IllegalArgumentException(
                    "Insufficient stock. Available quantity: "
                    + previousQuantity
            );
        }

        product.setQuantity(newQuantity);
        productRepository.save(product);

        StockMovement movement = new StockMovement();
        movement.setProduct(product);
        movement.setMovementType(movementType);
        movement.setQuantityChange(quantityChange);
        movement.setPreviousQuantity(previousQuantity);
        movement.setNewQuantity(newQuantity);
        movement.setReason(reason.trim());

        return stockMovementRepository.save(movement);
    }

    private void validateQuantity(Integer quantity) {

        if (quantity == null || quantity <= 0) {
            throw new IllegalArgumentException(
                    "Quantity must be greater than zero."
            );
        }
    }

    private void validateReason(String reason) {

        if (reason == null || reason.isBlank()) {
            throw new IllegalArgumentException(
                    "Reason is required."
            );
        }
    }
}
