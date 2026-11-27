package com.isms.backend.sales;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.UUID;

import com.isms.backend.product.Product;
import com.isms.backend.product.ProductRepository;
import com.isms.backend.user.Role;
import com.isms.backend.user.User;
import com.isms.backend.user.UserRepository;
import com.jayway.jsonpath.JsonPath;
import jakarta.servlet.http.Cookie;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.mock.web.MockHttpSession;
import org.springframework.security.core.session.SessionRegistry;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;
import org.springframework.transaction.annotation.Transactional;

import static org.junit.jupiter.api.Assertions.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
@Transactional
class SalesApiIntegrationTest {
    @Autowired MockMvc mvc;
    @Autowired UserRepository users;
    @Autowired ProductRepository products;
    @Autowired com.isms.backend.product.ProductService productService;
    @Autowired SaleRepository sales;
    @Autowired SaleService saleService;
    @Autowired PasswordEncoder encoder;
    @Autowired SessionRegistry sessions;
    MockHttpSession session;
    User seller;

    record Csrf(Cookie cookie, String token) {}

    private Csrf csrf() throws Exception {
        var request = get("/api/auth/csrf");
        if (session != null) request.session(session);
        MvcResult result = mvc.perform(request).andExpect(status().isOk()).andReturn();
        Cookie cookie = result.getResponse().getCookie("XSRF-TOKEN");
        assertNotNull(cookie);
        return new Csrf(cookie, JsonPath.read(result.getResponse().getContentAsString(), "$.token"));
    }

    private void login(Role role) throws Exception {
        String username = "api_sale_" + UUID.randomUUID();
        String password = "TestOnlySalesPassword123!";
        seller = users.saveAndFlush(new User("API Sale Test", username, encoder.encode(password), role));
        Csrf token = csrf();
        MvcResult result = mvc.perform(post("/api/auth/login")
                .cookie(token.cookie()).header("X-XSRF-TOKEN", token.token())
                .contentType("application/json")
                .content("{\"username\":\"" + username + "\",\"password\":\"" + password + "\"}"))
                .andExpect(status().isOk()).andReturn();
        session = (MockHttpSession) result.getRequest().getSession(false);
        assertNotNull(session);
    }

    @AfterEach
    void clearSession() {
        if (session != null && !session.isInvalid()) {
            sessions.removeSessionInformation(session.getId());
            session.invalidate();
        }
    }

    @Test
    void anonymousAccessIsForbidden() throws Exception {
        for (String path : new String[]{"/api/sales", "/api/sales/my", "/api/dashboard",
                "/api/dashboard/low-stock", "/api/reports/inventory", "/api/reports/low-stock",
                "/api/reports/sales?startDate=2026-01-01&endDate=2026-01-02"}) {
            mvc.perform(get(path)).andExpect(status().isForbidden());
        }
        Csrf token = csrf();
        mvc.perform(post("/api/sales").cookie(token.cookie()).header("X-XSRF-TOKEN", token.token())
                .contentType("application/json").content("{\"items\":[]}"))
                .andExpect(status().isForbidden());
    }

    @Test
    void authenticatedPostRequiresCsrfAndValidItems() throws Exception {
        login(Role.STAFF);
        long before = sales.count();
        mvc.perform(post("/api/sales").session(session)
                .contentType("application/json").content("{\"items\":[]}"))
                .andExpect(status().isForbidden());
        Csrf token = csrf();
        mvc.perform(post("/api/sales").session(session).cookie(token.cookie())
                .header("X-XSRF-TOKEN", token.token()).contentType("application/json")
                .content("{\"items\":[{\"productId\":1,\"quantity\":0}]}"))
                .andExpect(status().isBadRequest());
        assertEquals(before, sales.count());
    }

    @Test
    void managerSaleUsesAuthenticatedSellerAndUpdatesSharedData() throws Exception {
        login(Role.MANAGER);
        var input = new com.isms.backend.product.dto.CreateProductRequest();
        input.setSku("api_" + UUID.randomUUID());
        input.setName("API test product");
        input.setPrice(new BigDecimal("20.00"));
        input.setQuantity(5);
        input.setLowStockThreshold(3);
        Product p = productService.createProduct(input);
        long before = sales.count();
        Csrf token = csrf();
        MvcResult result = mvc.perform(post("/api/sales").session(session).cookie(token.cookie())
                .header("X-XSRF-TOKEN", token.token()).contentType("application/json")
                .content("{\"items\":[{\"productId\":" + p.getId() + ",\"quantity\":2}]}"))
                .andExpect(status().isCreated()).andExpect(jsonPath("$.soldBy").value(seller.getId()))
                .andExpect(jsonPath("$.totalAmount").value(40.0))
                .andExpect(jsonPath("$.items[0].quantity").value(2)).andReturn();
        Number saleId = JsonPath.read(result.getResponse().getContentAsString(), "$.id");
        assertEquals(3, products.findById(p.getId()).orElseThrow().getQuantity());
        mvc.perform(get("/api/sales/" + saleId).session(session)).andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(saleId));
        mvc.perform(get("/api/dashboard").session(session)).andExpect(status().isOk())
                .andExpect(jsonPath("$.totalSales").value(before + 1));
        mvc.perform(get("/api/reports/inventory").session(session)).andExpect(status().isOk())
                .andExpect(jsonPath("$.products[?(@.productId == " + p.getId() + ")].quantity").value(org.hamcrest.Matchers.hasItem(3)));
        LocalDate today = LocalDate.now();
        mvc.perform(get("/api/reports/sales").session(session).param("startDate", today.toString())
                .param("endDate", today.toString())).andExpect(status().isOk())
                .andExpect(jsonPath("$.sales[?(@.id == " + saleId + ")]").isNotEmpty());
    }

    @Test
    void staffCanReadOnlyOwnSales() throws Exception {
        login(Role.STAFF);
        var other = users.saveAndFlush(new User("Other seller", "other_" + UUID.randomUUID(),
                "test-only-not-a-login-hash", Role.STAFF));
        var own = sales.saveAndFlush(new Sale(new BigDecimal("10.00"), seller.getId()));
        var foreign = sales.saveAndFlush(new Sale(new BigDecimal("20.00"), other.getId()));
        mvc.perform(get("/api/sales/my").session(session)).andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(1))
                .andExpect(jsonPath("$[0].id").value(own.getId().intValue()));
        mvc.perform(get("/api/sales").session(session)).andExpect(status().isForbidden());
        mvc.perform(get("/api/sales/" + own.getId()).session(session)).andExpect(status().isForbidden());
        mvc.perform(get("/api/sales/" + foreign.getId()).session(session)).andExpect(status().isForbidden());
        // The own-detail endpoint needs its own Staff matcher in SecurityConfig.
        assertEquals(own.getId(), saleService.getMySaleById(own.getId(), seller.getUsername()).id());
        var ex = assertThrows(org.springframework.web.server.ResponseStatusException.class,
                () -> saleService.getMySaleById(foreign.getId(), seller.getUsername()));
        assertEquals(org.springframework.http.HttpStatus.NOT_FOUND, ex.getStatusCode());
    }

    @Test
    void ownerCanReadOtherSellersSales() throws Exception {
        login(Role.OWNER);
        var other = users.saveAndFlush(new User("Other seller", "other_" + UUID.randomUUID(),
                "test-only-not-a-login-hash", Role.STAFF));
        var foreign = sales.saveAndFlush(new Sale(new BigDecimal("20.00"), other.getId()));
        mvc.perform(get("/api/sales/" + foreign.getId()).session(session)).andExpect(status().isOk());
        mvc.perform(get("/api/sales").session(session)).andExpect(status().isOk())
                .andExpect(jsonPath("$[?(@.id == " + foreign.getId() + ")]").isNotEmpty());
    }

    @Test
    void managerCanReadOtherSellersSales() throws Exception {
        login(Role.MANAGER);
        var other = users.saveAndFlush(new User("Other seller", "other_" + UUID.randomUUID(),
                "test-only-not-a-login-hash", Role.STAFF));
        var foreign = sales.saveAndFlush(new Sale(new BigDecimal("20.00"), other.getId()));
        mvc.perform(get("/api/sales/" + foreign.getId()).session(session)).andExpect(status().isOk());
        mvc.perform(get("/api/sales").session(session)).andExpect(status().isOk())
                .andExpect(jsonPath("$[?(@.id == " + foreign.getId() + ")]").isNotEmpty());
    }

    @Test
    void staffCanCreateSaleAndReadIt() throws Exception {
        login(Role.STAFF);
        var input = new com.isms.backend.product.dto.CreateProductRequest();
        input.setSku("staff_" + UUID.randomUUID());
        input.setName("Staff sale product");
        input.setPrice(new BigDecimal("12.00"));
        input.setQuantity(3);
        input.setLowStockThreshold(1);
        var p = productService.createProduct(input);
        var token = csrf();
        var result = mvc.perform(post("/api/sales").session(session).cookie(token.cookie())
                .header("X-XSRF-TOKEN", token.token()).contentType("application/json")
                .content("{\"items\":[{\"productId\":" + p.getId() + ",\"quantity\":1}]}"))
                .andExpect(status().isCreated()).andExpect(jsonPath("$.soldBy").value(seller.getId())).andReturn();
        Number id = JsonPath.read(result.getResponse().getContentAsString(), "$.id");
        mvc.perform(get("/api/sales/my").session(session)).andExpect(status().isOk())
                .andExpect(jsonPath("$[?(@.id == " + id + ")].items[0].quantity").value(org.hamcrest.Matchers.hasItem(1)));
    }

    @Test
    void staffCanReadOperationalLowStockButNotAggregateReports() throws Exception {
        login(Role.STAFF);
        var low = product(2, 2);
        var high = product(3, 2);
        mvc.perform(get("/api/dashboard/low-stock").session(session)).andExpect(status().isOk())
                .andExpect(jsonPath("$[?(@.productId == " + low.getId() + ")].quantity")
                        .value(org.hamcrest.Matchers.hasItem(2)))
                .andExpect(jsonPath("$[?(@.productId == " + high.getId() + ")]").isEmpty())
                .andExpect(jsonPath("$[?(@.productId == " + low.getId() + ")].inventoryValue").isEmpty());
        for (String path : new String[]{"/api/dashboard", "/api/reports/inventory",
                "/api/reports/low-stock", "/api/reports/sales?startDate=2026-01-01&endDate=2026-01-02"}) {
            mvc.perform(get(path).session(session)).andExpect(status().isForbidden());
        }
    }

    @Test
    void ownerCanReadAggregateDashboardAndReports() throws Exception {
        login(Role.OWNER);
        mvc.perform(get("/api/dashboard").session(session)).andExpect(status().isOk());
        mvc.perform(get("/api/reports/inventory").session(session)).andExpect(status().isOk());
        mvc.perform(get("/api/reports/low-stock").session(session)).andExpect(status().isOk());
        mvc.perform(get("/api/reports/sales").session(session).param("startDate", "2026-01-01")
                .param("endDate", "2026-01-02")).andExpect(status().isOk());
    }

    @Test
    void managerOwnDetailDoesNotExposeOtherSellers() throws Exception {
        login(Role.MANAGER);
        var other = users.saveAndFlush(new User("Other seller", "other_" + UUID.randomUUID(),
                "test-only-not-a-login-hash", Role.STAFF));
        var own = sales.saveAndFlush(new Sale(new BigDecimal("10.00"), seller.getId()));
        var foreign = sales.saveAndFlush(new Sale(new BigDecimal("20.00"), other.getId()));
        mvc.perform(get("/api/sales/my/" + own.getId()).session(session)).andExpect(status().isOk());
        mvc.perform(get("/api/sales/my/" + foreign.getId()).session(session)).andExpect(status().isNotFound());
    }

    private Product product(int quantity, int threshold) {
        var input = new com.isms.backend.product.dto.CreateProductRequest();
        input.setSku("low_" + UUID.randomUUID());
        input.setName("Low stock API test product");
        input.setPrice(new BigDecimal("10.00"));
        input.setQuantity(quantity);
        input.setLowStockThreshold(threshold);
        return productService.createProduct(input);
    }

    @Test
    void managerCanReadReportsButInvalidDatesAndUnknownSaleAreRejected() throws Exception {
        login(Role.MANAGER);
        mvc.perform(get("/api/reports/inventory").session(session)).andExpect(status().isOk());
        mvc.perform(get("/api/reports/low-stock").session(session)).andExpect(status().isOk());
        mvc.perform(get("/api/reports/sales").session(session).param("startDate", "2026-02-01")
                .param("endDate", "2026-01-01")).andExpect(status().isBadRequest());
        mvc.perform(get("/api/reports/sales").session(session).param("startDate", "not-a-date")
                .param("endDate", "2026-01-01")).andExpect(status().isBadRequest());
        mvc.perform(get("/api/sales/" + Long.MAX_VALUE).session(session)).andExpect(status().isNotFound());
    }
}
