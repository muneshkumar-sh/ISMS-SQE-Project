package com.isms.backend.product;

import java.math.BigDecimal;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.security.test.context.support.WithMockUser;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import org.springframework.test.web.servlet.MockMvc;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import org.springframework.transaction.annotation.Transactional;

@SpringBootTest
@AutoConfigureMockMvc
class ProductControllerTest {

    @Autowired
    private MockMvc mockMvc;
    @Autowired
    private ProductRepository productRepository;

    @Test
    void unauthenticatedUserCannotAccessProducts() throws Exception {

        mockMvc.perform(get("/api/products"))
                .andExpect(status().isForbidden());
    }

    @Test
    @WithMockUser(username = "testuser")
    void authenticatedUserCanAccessProducts() throws Exception {

        mockMvc.perform(get("/api/products"))
                .andExpect(status().isOk());
    }

    @Test

    @Transactional
    @WithMockUser(username = "testuser")
    void authenticatedUserCanCreateProduct() throws Exception {

        mockMvc.perform(post("/api/products")
                .with(csrf())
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
    @WithMockUser(username = "testuser")
    void shouldRejectProductWithInvalidData() throws Exception {

        mockMvc.perform(post("/api/products")
                .with(csrf())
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
    @WithMockUser(username = "testuser")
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
    @WithMockUser(username = "testuser")
    void shouldReturnNotFoundForNonExistingProduct() throws Exception {

        mockMvc.perform(get("/api/products/999999"))
                .andExpect(status().isNotFound());
    }

    @Test
    @WithMockUser(username = "testuser")
    void authenticatedUserCanGetAllProducts() throws Exception {

        mockMvc.perform(get("/api/products"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$").isArray());
    }

    @Test
    @Transactional
    @WithMockUser(username = "testuser")
    void authenticatedUserCanUpdateProduct() throws Exception {

        Product product = new Product();
        product.setSku("UPDATE-101");
        product.setName("Old Product Name");
        product.setPrice(new BigDecimal("1000.00"));
        product.setQuantity(5);
        product.setLowStockThreshold(2);

        Product savedProduct = productRepository.saveAndFlush(product);

        mockMvc.perform(put("/api/products/" + savedProduct.getId())
                .with(csrf())
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                        {
                            "sku": "UPDATE-101",
                            "name": "Updated Product Name",
                            "description": "Updated through controller test",
                            "price": 1200.00,
                            "quantity": 8,
                            "lowStockThreshold": 3
                        }
                        """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.name").value("Updated Product Name"))
                .andExpect(jsonPath("$.quantity").value(8));
    }

    @Test
    @WithMockUser(username = "testuser")
    void shouldReturnNotFoundWhenUpdatingNonExistingProduct() throws Exception {

        mockMvc.perform(put("/api/products/999999")
                .with(csrf())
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
    @WithMockUser(username = "testuser")
    void authenticatedUserCanDeleteProduct() throws Exception {

        Product product = new Product();
        product.setSku("DELETE-101");
        product.setName("Product to Delete");
        product.setPrice(new BigDecimal("500.00"));
        product.setQuantity(5);
        product.setLowStockThreshold(2);

        Product savedProduct = productRepository.saveAndFlush(product);

        mockMvc.perform(delete("/api/products/" + savedProduct.getId())
                .with(csrf()))
                .andExpect(status().isNoContent());
    }

    @Test
    @WithMockUser(username = "testuser")
    void shouldReturnNotFoundWhenDeletingNonExistingProduct() throws Exception {

        mockMvc.perform(delete("/api/products/999999")
                .with(csrf()))
                .andExpect(status().isNotFound());
    }

}
