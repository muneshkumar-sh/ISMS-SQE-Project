package com.isms.backend.product.stock;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import com.isms.backend.product.Product;

public interface StockMovementRepository
        extends JpaRepository<StockMovement, Long> {

    List<StockMovement> findByProductIdOrderByCreatedAtDesc(Long productId);

    boolean existsByProductId(Long productId);

    default StockMovement createTestMovement(
            Product product,
            StockMovementType movementType,
            Integer quantityChange,
            Integer previousQuantity,
            Integer newQuantity,
            String reason) {

        StockMovement movement = new StockMovement();
        movement.setProduct(product);
        movement.setMovementType(movementType);
        movement.setQuantityChange(quantityChange);
        movement.setPreviousQuantity(previousQuantity);
        movement.setNewQuantity(newQuantity);
        movement.setReason(reason);

        return save(movement);
    }
}
