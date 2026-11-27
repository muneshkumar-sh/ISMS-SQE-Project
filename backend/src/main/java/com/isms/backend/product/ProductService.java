
package com.isms.backend.product;

import java.util.List;
import java.util.Optional;

import org.springframework.stereotype.Service;

import com.isms.backend.product.dto.CreateProductRequest;
import com.isms.backend.product.dto.UpdateProductRequest;
import com.isms.backend.product.exception.DuplicateSkuException;
import com.isms.backend.product.exception.ProductHasStockHistoryException;
import com.isms.backend.product.exception.ProductNotFoundException;
import com.isms.backend.product.stock.StockMovementRepository;

@Service
public class ProductService {

    private final ProductRepository productRepository;
    private final StockMovementRepository stockMovementRepository;

    public ProductService(
            ProductRepository productRepository,
            StockMovementRepository stockMovementRepository) {
        this.productRepository = productRepository;
        this.stockMovementRepository = stockMovementRepository;
    }

    public List<Product> getAllProducts() {
        return productRepository.findAll();
    }

    public Optional<Product> getProductById(Long id) {
        return productRepository.findById(id);
    }

    public Product createProduct(CreateProductRequest request) {

        if (isSkuTaken(request.getSku())) {
            throw new DuplicateSkuException(request.getSku());
        }

        Product product = new Product();

        product.setSku(request.getSku());
        product.setName(request.getName());
        product.setDescription(request.getDescription());
        product.setPrice(request.getPrice());
        product.setQuantity(request.getQuantity());
        product.setLowStockThreshold(request.getLowStockThreshold());

        return productRepository.save(product);
    }

    public Product updateProduct(Long id, UpdateProductRequest request) {

        Product existingProduct = productRepository.findById(id)
                .orElseThrow(() -> new ProductNotFoundException(id));

        if (isSkuTakenByAnotherProduct(request.getSku(), id)) {
            throw new DuplicateSkuException(request.getSku());
        }

        existingProduct.setSku(request.getSku());
        existingProduct.setName(request.getName());
        existingProduct.setDescription(request.getDescription());
        existingProduct.setPrice(request.getPrice());
        existingProduct.setLowStockThreshold(request.getLowStockThreshold());

        return productRepository.save(existingProduct);
    }

    public void deleteProduct(Long id) {
        Product product = productRepository.findById(id)
                .orElseThrow(() -> new ProductNotFoundException(id));

        if (stockMovementRepository.existsByProductId(id)) {
            throw new ProductHasStockHistoryException(id);
        }

        productRepository.delete(product);
    }

    public boolean isSkuTaken(String sku) {
        return productRepository.existsBySku(sku);
    }

    public boolean isSkuTakenByAnotherProduct(String sku, Long id) {
        return productRepository.existsBySkuAndIdNot(sku, id);
    }
}
