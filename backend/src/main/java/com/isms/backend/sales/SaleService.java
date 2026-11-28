package com.isms.backend.sales;

import java.util.List;
import java.util.ArrayList;
import java.util.TreeMap;
import java.math.BigDecimal;

import com.isms.backend.product.Product;
import com.isms.backend.product.ProductRepository;
import com.isms.backend.product.stock.StockService;
import com.isms.backend.user.User;
import com.isms.backend.user.UserRepository;
import com.isms.backend.sales.dto.CreateSaleRequest;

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

    private final ProductRepository productRepository;
    private final StockService stockService;
    private final UserRepository userRepository;

    private static final BigDecimal MAX_TOTAL = new BigDecimal("9999999999999999.99");

    public SaleService(
            SaleRepository saleRepository,
            SaleItemRepository saleItemRepository,
            ProductRepository productRepository,
            StockService stockService,
            UserRepository userRepository) {

        this.saleRepository = saleRepository;
        this.saleItemRepository = saleItemRepository;
        this.productRepository = productRepository;
        this.stockService = stockService;
        this.userRepository = userRepository;
    }

    @Transactional
    public SaleResponse createSale(CreateSaleRequest request, String username) {
        User seller = userRepository.findByUsernameForUpdate(username)
                .filter(User::isActive)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.FORBIDDEN, "Active seller account required"));

        if (request == null || request.items() == null || request.items().isEmpty()) {
            throw badRequest("At least one sale item is required");
        }
        // Combine duplicates and acquire product locks in ascending ID order.
        var quantities = new TreeMap<Long, Integer>();
        for (var item : request.items()) {
            if (item == null || item.productId() == null || item.productId() <= 0
                    || item.quantity() == null || item.quantity() <= 0) {
                throw badRequest("Positive product ID and quantity are required");
            }
            try {
                quantities.merge(item.productId(), item.quantity(), Math::addExact);
            } catch (ArithmeticException ex) {
                throw badRequest("Quantity exceeds the supported limit");
            }
        }

        record Line(Long id, int quantity, BigDecimal price) {}
        var lines = new ArrayList<Line>();
        BigDecimal total = BigDecimal.ZERO;
        for (var entry : quantities.entrySet()) {
            Product product = productRepository.findByIdForUpdate(entry.getKey())
                    .orElseThrow(() -> new ResponseStatusException(
                            HttpStatus.NOT_FOUND, "Product not found: " + entry.getKey()));
            if (product.getQuantity() < entry.getValue()) {
                throw new ResponseStatusException(HttpStatus.CONFLICT,
                        "Insufficient stock for product " + product.getId());
            }
            // Never accept price or seller ID from the client.
            BigDecimal price = product.getPrice();
            total = total.add(price.multiply(BigDecimal.valueOf(entry.getValue())));
            if (total.compareTo(MAX_TOTAL) > 0) {
                throw badRequest("Sale total exceeds the supported limit");
            }
            lines.add(new Line(entry.getKey(), entry.getValue(), price));
        }

        Sale sale = saleRepository.save(new Sale(total, seller.getId()));
        var items = new ArrayList<SaleItem>();
        for (Line line : lines) {
            // StockService joins this transaction and records the stock movement.
            stockService.stockOut(line.id(), line.quantity(), "Sale #" + sale.getId());
            items.add(new SaleItem(sale, line.id(), line.quantity(), line.price()));
        }
        List<SaleItemResponse> responses = saleItemRepository.saveAll(items).stream()
                .map(this::toSaleItemResponse).toList();
        return new SaleResponse(sale.getId(), sale.getTotalAmount(),
                sale.getSaleDate(), sale.getSoldBy(), responses);
    }

    private ResponseStatusException badRequest(String message) {
        return new ResponseStatusException(HttpStatus.BAD_REQUEST, message);
    }

    // API reads are scoped using the authenticated account, never a client-supplied seller ID.
    public List<SaleResponse> getAllSales(String username) {
        User viewer = activeViewer(username);
        var sales = viewer.getRole() == com.isms.backend.user.Role.STAFF
                ? saleRepository.findBySoldBy(viewer.getId())
                : saleRepository.findAll();
        return sales.stream().map(this::toSaleResponse).toList();
    }

    public SaleResponse getSaleById(Long id, String username) {
        User viewer = activeViewer(username);
        Sale sale = saleRepository.findById(id)
                .filter(s -> viewer.getRole() != com.isms.backend.user.Role.STAFF
                        || viewer.getId().equals(s.getSoldBy()))
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND,
                        "Sale not found with ID: " + id));
        return toSaleResponse(sale);
    }

    public List<SaleResponse> getMySales(String username) {
        User viewer = activeViewer(username);
        return saleRepository.findBySoldBy(viewer.getId()).stream()
                .map(this::toSaleResponse).toList();
    }

    public SaleResponse getMySaleById(Long id, String username) {
        User viewer = activeViewer(username);
        Sale sale = saleRepository.findById(id)
                .filter(s -> viewer.getId().equals(s.getSoldBy()))
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND,
                        "Sale not found with ID: " + id));
        return toSaleResponse(sale);
    }

    private User activeViewer(String username) {
        return userRepository.findByUsername(username).filter(User::isActive)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.FORBIDDEN,
                        "Active user account required"));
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

    public SaleResponse toSaleResponse(Sale sale) {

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
