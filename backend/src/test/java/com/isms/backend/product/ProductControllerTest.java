
package com.isms.backend.product;

import java.math.BigDecimal;

import com.isms.backend.product.stock.StockMovementRepository;
import com.isms.backend.product.stock.StockMovementType;
import com.jayway.jsonpath.JsonPath;

import jakarta.servlet.http.Cookie;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;
import org.springframework.test.web.servlet.request.RequestPostProcessor;
import org.springframework.transaction.annotation.Transactional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;

import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.cookie;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
class ProductControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ProductRepository productRepository;

    @Autowired
    private StockMovementRepository stockMovementRepository;

    // Obtain a real CSRF token from the application's endpoint.
    private RequestPostProcessor realCsrf() throws Exception {

        MvcResult result = mockMvc.perform(
                get("/api/auth/csrf")
        )
                .andExpect(status().isOk())
                .andExpect(cookie().exists("XSRF-TOKEN"))
                .andExpect(jsonPath("$.headerName")
                        .value("X-XSRF-TOKEN"))
                .andReturn();

        Cookie csrfCookie = result.getResponse()
                .getCookie("XSRF-TOKEN");

        assertNotNull(csrfCookie);

        String token = JsonPath.read(
                result.getResponse().getContentAsString(),
                "$.token"
        );

        assertNotNull(token);
        assertFalse(token.isBlank());

        return request -> {

            request.setCookies(csrfCookie);
            request.addHeader("X-XSRF-TOKEN", token);

            return request;
        };
    }

    @Test
    void unauthenticatedUserCannotAccessProducts() throws Exception {

        mockMvc.perform(get("/api/products"))
                .andExpect(status().isForbidden());
    }

    @Test
    @WithMockUser(username = "testuser", roles = "MANAGER")
    void authenticatedUserCanAccessProducts() throws Exception {

        mockMvc.perform(get("/api/products"))
                .andExpect(status().isOk());
    }

    @Test
    @Transactional
    @WithMockUser(username = "testuser", roles = "MANAGER")
    void authenticatedUserCanCreateProduct() throws Exception {

        mockMvc.perform(post("/api/products")
                .with(realCsrf())
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                        {
                            "sku": "TEST-101",
                            "name": "Test Keyboard",
                            "description": "Keyboard for controller testing",
                            "price": 1500.00,
                            "quantity": 10,
                            "lowStockThreshold": 2
                        }
                        """))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.sku").value("TEST-101"))
                .andExpect(jsonPath("$.name").value("Test Keyboard"));
    }

    @Test
    @Transactional
    @WithMockUser(username = "testuser", roles = "MANAGER")
    void shouldRejectProductWithInvalidData() throws Exception {

        mockMvc.perform(post("/api/products")
                .with(realCsrf())
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                        {
                            "sku": "",
                            "name": "",
                            "price": -100.00,
                            "quantity": -5,
                            "lowStockThreshold": 2
                        }
                        """))
                .andExpect(status().isBadRequest());
    }

    @Test
    @Transactional
    @WithMockUser(username = "testuser", roles = "MANAGER")
    void authenticatedUserCanGetProductById() throws Exception {

        Product product = new Product();
        product.setSku("GET-101");
        product.setName("Test Mouse");
        product.setPrice(new BigDecimal("800.00"));
        product.setQuantity(5);
        product.setLowStockThreshold(2);

        Product savedProduct = productRepository.saveAndFlush(product);

        mockMvc.perform(get("/api/products/" + savedProduct.getId()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.sku").value("GET-101"))
                .andExpect(jsonPath("$.name").value("Test Mouse"));
    }

    @Test
    @WithMockUser(username = "testuser", roles = "MANAGER")
    void shouldReturnNotFoundForNonExistingProduct() throws Exception {

        mockMvc.perform(get("/api/products/999999"))
                .andExpect(status().isNotFound());
    }

    @Test
    @WithMockUser(username = "testuser", roles = "MANAGER")
    void authenticatedUserCanGetAllProducts() throws Exception {

        mockMvc.perform(get("/api/products"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$").isArray());
    }

    @Test
    @Transactional
    @WithMockUser(username = "testuser", roles = "MANAGER")
    void authenticatedUserCanUpdateProduct() throws Exception {

        Product product = new Product();
        product.setSku("UPDATE-101");
        product.setName("Old Product Name");
        product.setPrice(new BigDecimal("1000.00"));
        product.setQuantity(5);
        product.setLowStockThreshold(2);

        Product savedProduct = productRepository.saveAndFlush(product);

        mockMvc.perform(put("/api/products/" + savedProduct.getId())
                .with(realCsrf())
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                        {
                            "sku": "UPDATE-101",
                            "name": "Updated Product Name",
                            "description": "Updated through controller test",
                            "price": 1200.00,
                            "lowStockThreshold": 3
                        }
                        """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.name").value("Updated Product Name"))
                .andExpect(jsonPath("$.price").value(1200.00))
                .andExpect(jsonPath("$.quantity").value(5));
    }

    @Test
    @WithMockUser(username = "testuser", roles = "MANAGER")
    void shouldReturnNotFoundWhenUpdatingNonExistingProduct() throws Exception {

        mockMvc.perform(put("/api/products/999999")
                .with(realCsrf())
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                        {
                            "sku": "UPDATE-999",
                            "name": "Missing Product",
                            "description": "Product does not exist",
                            "price": 1000.00,
                            "quantity": 5,
                            "lowStockThreshold": 2
                        }
                        """))
                .andExpect(status().isNotFound());
    }

    @Test
    @Transactional
    @WithMockUser(username = "testuser", roles = "MANAGER")
    void authenticatedUserCanDeleteProduct() throws Exception {

        Product product = new Product();
        product.setSku("DELETE-101");
        product.setName("Product to Delete");
        product.setPrice(new BigDecimal("500.00"));
        product.setQuantity(5);
        product.setLowStockThreshold(2);

        Product savedProduct = productRepository.saveAndFlush(product);

        mockMvc.perform(delete("/api/products/" + savedProduct.getId())
                .with(realCsrf()))
                .andExpect(status().isNoContent());
    }

    @Test
    @Transactional
    @WithMockUser(username = "testuser", roles = "MANAGER")
    void shouldReturnConflictWhenDeletingProductWithStockHistory()
            throws Exception {

        Product product = new Product();
        product.setSku("DELETE-HISTORY-101");
        product.setName("Product With Stock History");
        product.setPrice(new BigDecimal("500.00"));
        product.setQuantity(10);
        product.setLowStockThreshold(2);

        Product savedProduct = productRepository.saveAndFlush(product);

        stockMovementRepository.createTestMovement(
                savedProduct,
                StockMovementType.STOCK_IN,
                10,
                0,
                10,
                "Initial stock for controller test"
        );

        mockMvc.perform(delete("/api/products/" + savedProduct.getId())
                .with(realCsrf()))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.message")
                        .value("Product with ID " + savedProduct.getId()
                                + " cannot be deleted because it has stock movement history."));
    }

    @Test
    @WithMockUser(username = "testuser", roles = "MANAGER")
    void shouldReturnNotFoundWhenDeletingNonExistingProduct()
            throws Exception {

        mockMvc.perform(delete("/api/products/999999")
                .with(realCsrf()))
                .andExpect(status().isNotFound());
    }

    @Test
    @Transactional
    @WithMockUser(username = "testuser", roles = "MANAGER")
    void shouldRejectProductWithSkuExceeding50Characters()
            throws Exception {

        mockMvc.perform(post("/api/products")
                .with(realCsrf())
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                        {
                            "sku": "%s",
                            "name": "Valid Product",
                            "price": 100.00,
                            "quantity": 5,
                            "lowStockThreshold": 2
                        }
                        """.formatted("S".repeat(51))))
                .andExpect(status().isBadRequest());
    }

    @Test
    @Transactional
    @WithMockUser(username = "testuser", roles = "MANAGER")
    void shouldRejectProductWithNameExceeding150Characters()
            throws Exception {

        mockMvc.perform(post("/api/products")
                .with(realCsrf())
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                        {
                            "sku": "VALID-201",
                            "name": "%s",
                            "price": 100.00,
                            "quantity": 5,
                            "lowStockThreshold": 2
                        }
                        """.formatted("N".repeat(151))))
                .andExpect(status().isBadRequest());
    }

    @Test
    @Transactional
    @WithMockUser(username = "testuser", roles = "MANAGER")
    void shouldRejectUpdateWithSkuExceeding50Characters()
            throws Exception {

        Product product = new Product();
        product.setSku("UPDATE-201");
        product.setName("Valid Product");
        product.setPrice(new BigDecimal("100.00"));
        product.setQuantity(5);
        product.setLowStockThreshold(2);

        Product savedProduct = productRepository.saveAndFlush(product);

        mockMvc.perform(put("/api/products/" + savedProduct.getId())
                .with(realCsrf())
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                        {
                            "sku": "%s",
                            "name": "Updated Product",
                            "price": 150.00,
                            "lowStockThreshold": 2
                        }
                        """.formatted("S".repeat(51))))
                .andExpect(status().isBadRequest());
    }

    @Test
    @Transactional
    @WithMockUser(username = "testuser", roles = "MANAGER")
    void shouldRejectUpdateWithNameExceeding150Characters()
            throws Exception {

        Product product = new Product();
        product.setSku("UPDATE-202");
        product.setName("Valid Product");
        product.setPrice(new BigDecimal("100.00"));
        product.setQuantity(5);
        product.setLowStockThreshold(2);

        Product savedProduct = productRepository.saveAndFlush(product);

        mockMvc.perform(put("/api/products/" + savedProduct.getId())
                .with(realCsrf())
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                        {
                            "sku": "UPDATE-202",
                            "name": "%s",
                            "price": 150.00,
                            "lowStockThreshold": 2
                        }
                        """.formatted("N".repeat(151))))
                .andExpect(status().isBadRequest());
    }

    @Test
    @Transactional
    @WithMockUser(username = "testuser", roles = "MANAGER")
    void shouldReturnBadRequestWhenStockWithdrawalExceedsAvailableQuantity()
            throws Exception {

        Product product = new Product();
        product.setSku("INSUFFICIENT-STOCK-101");
        product.setName("Insufficient Stock Test");
        product.setPrice(new BigDecimal("500.00"));
        product.setQuantity(5);
        product.setLowStockThreshold(2);

        Product savedProduct = productRepository.saveAndFlush(product);

        mockMvc.perform(post(
                "/api/products/" + savedProduct.getId() + "/stock/out")
                .with(realCsrf())
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                        {
                            "quantityChange": 10,
                            "reason": "Testing insufficient stock"
                        }
                        """))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message")
                        .value("Insufficient stock. Available quantity: 5"));

        Product unchangedProduct = productRepository
                .findById(savedProduct.getId())
                .orElseThrow();

        assertEquals(5, unchangedProduct.getQuantity());

        assertEquals(
                0,
                stockMovementRepository
                        .findByProductIdOrderByCreatedAtDesc(savedProduct.getId())
                        .size());
    }

    @Test
    @Transactional
    @WithMockUser(username = "testuser", roles = "MANAGER")
    void shouldRejectStockMovementReasonExceeding255Characters()
            throws Exception {

        Product product = new Product();
        product.setSku("REASON-LIMIT-101");
        product.setName("Reason Length Test");
        product.setPrice(new BigDecimal("500.00"));
        product.setQuantity(10);
        product.setLowStockThreshold(2);

        Product savedProduct = productRepository.saveAndFlush(product);

        mockMvc.perform(post(
                "/api/products/" + savedProduct.getId() + "/stock/in")
                .with(realCsrf())
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                        {
                            "quantityChange": 5,
                            "reason": "%s"
                        }
                        """.formatted("R".repeat(256))))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errors.reason")
                        .value("Reason must not exceed 255 characters."));
    }

    // ==========================================
    // Role-Based Authorization Tests
    // ==========================================

    @Test
    @WithMockUser(roles = "OWNER")
    void ownerCanViewProducts() throws Exception {
        mockMvc.perform(get("/api/products"))
                .andExpect(status().isOk());
    }

    @Test
    @WithMockUser(roles = "STAFF")
    void staffCanViewProducts() throws Exception {
        mockMvc.perform(get("/api/products"))
                .andExpect(status().isOk());
    }

    @Test
    @Transactional
    @WithMockUser(roles = "OWNER")
    void ownerCanCreateProduct() throws Exception {
        mockMvc.perform(post("/api/products")
                .with(realCsrf())
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                        {
                            "sku": "RBAC-OWNER-001",
                            "name": "Authorization Test Product",
                            "price": 500.00,
                            "quantity": 10,
                            "lowStockThreshold": 2
                        }
                        """))
                .andExpect(status().isCreated());
    }

    @Test
    @WithMockUser(roles = "STAFF")
    void staffCannotCreateProduct() throws Exception {
        mockMvc.perform(post("/api/products")
                .with(realCsrf())
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                        {
                            "sku": "RBAC-STAFF-001",
                            "name": "Unauthorized Product",
                            "price": 500.00,
                            "quantity": 10,
                            "lowStockThreshold": 2
                        }
                        """))
                .andExpect(status().isForbidden());
    }

    @Test
    @WithMockUser(roles = "STAFF")
    void staffCannotUpdateProduct() throws Exception {
        mockMvc.perform(put("/api/products/1")
                .with(realCsrf())
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                        {
                            "sku": "RBAC-001",
                            "name": "Unauthorized Update",
                            "price": 500.00,
                            "lowStockThreshold": 2
                        }
                        """))
                .andExpect(status().isForbidden());
    }

    @Test
    @WithMockUser(roles = "STAFF")
    void staffCannotDeleteProduct() throws Exception {
        mockMvc.perform(delete("/api/products/1")
                .with(realCsrf()))
                .andExpect(status().isForbidden());
    }

    @Test
    @WithMockUser(roles = "STAFF")
    void staffCannotPerformStockIn() throws Exception {
        mockMvc.perform(post("/api/products/1/stock/in")
                .with(realCsrf())
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                        {
                            "quantity": 5,
                            "reason": "Unauthorized stock in"
                        }
                        """))
                .andExpect(status().isForbidden());
    }

    @Test
    @WithMockUser(roles = "STAFF")
    void staffCannotPerformStockOut() throws Exception {
        mockMvc.perform(post("/api/products/1/stock/out")
                .with(realCsrf())
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                        {
                            "quantity": 5,
                            "reason": "Unauthorized stock out"
                        }
                        """))
                .andExpect(status().isForbidden());
    }

    @Test
    @WithMockUser(roles = "STAFF")
    void staffCannotAdjustStock() throws Exception {
        mockMvc.perform(post("/api/products/1/stock/adjust")
                .with(realCsrf())
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                        {
                            "quantity": 5,
                            "reason": "Unauthorized adjustment"
                        }
                        """))
                .andExpect(status().isForbidden());
    }

    @Test
    @WithMockUser(roles = "STAFF")
    void staffCannotViewStockMovementHistory() throws Exception {
        mockMvc.perform(get("/api/products/1/stock/movements"))
                .andExpect(status().isForbidden());
    }

    @Test
    @WithMockUser(roles = "USER")
    void unknownRoleCannotAccessProducts() throws Exception {
        mockMvc.perform(get("/api/products"))
                .andExpect(status().isForbidden());
    }

    @Test
    @WithMockUser(roles = "MANAGER")
    void managerCannotCreateProductWithoutCsrf() throws Exception {
        mockMvc.perform(post("/api/products")
                .contentType(MediaType.APPLICATION_JSON)
                .content("{}"))
                .andExpect(status().isForbidden());
    }

    @Test
    @WithMockUser(roles = "OWNER")
    void ownerCannotAccessUnspecifiedEndpoint() throws Exception {
        mockMvc.perform(get("/api/unknown-endpoint"))
                .andExpect(status().isForbidden());
    }
}
