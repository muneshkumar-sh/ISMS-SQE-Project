package com.isms.backend.product.exception;

public class ProductHasStockHistoryException extends RuntimeException {

    public ProductHasStockHistoryException(Long productId) {
        super("Product with ID " + productId
                + " cannot be deleted because it has stock movement history.");
    }
}