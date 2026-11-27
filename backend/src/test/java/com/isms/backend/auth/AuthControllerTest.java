
package com.isms.backend.auth;

import com.isms.backend.user.Role;
import com.isms.backend.user.User;
import com.isms.backend.user.UserRepository;
import com.jayway.jsonpath.JsonPath;

import jakarta.servlet.http.Cookie;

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
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
class AuthControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Autowired
    private SessionRegistry sessionRegistry;

    // Test 1: Unauthenticated access must be rejected
        @Test
        void unauthenticatedUserCannotAccessMe()
                throws Exception {

        mockMvc.perform(get("/api/auth/me"))
                .andExpect(status().isForbidden())
                .andExpect(content().contentTypeCompatibleWith("application/json"))
                .andExpect(jsonPath("$.timestamp").isNotEmpty())
                .andExpect(jsonPath("$.status").value(403))
                .andExpect(jsonPath("$.error").value("Forbidden"))
                .andExpect(jsonPath("$.message").value("Authentication required. Please login."))
                .andExpect(jsonPath("$.path").value("/api/auth/me"))
                .andExpect(jsonPath("$.errors").doesNotExist());
        }

    // Test 2: Owner can login with valid credentials
    @Test
    @Transactional
    void ownerCanLoginWithValidCredentials()
            throws Exception {

        String username = "test_owner_login";
        String password = "TestOwnerPassword123!";

        User testOwner = new User(
                "Test Owner",
                username,
                passwordEncoder.encode(password),
                Role.OWNER
        );

        userRepository.saveAndFlush(testOwner);

        // Retrieve actual CSRF token and cookie
        MvcResult csrfResult = mockMvc.perform(
                        get("/api/auth/csrf")
                )
                .andExpect(status().isOk())
                .andExpect(
                        cookie().exists("XSRF-TOKEN")
                )
                .andExpect(
                        jsonPath("$.headerName")
                                .value("X-XSRF-TOKEN")
                )
                .andExpect(
                        jsonPath("$.token").isNotEmpty()
                )
                .andReturn();

        Cookie csrfCookie = csrfResult
                .getResponse()
                .getCookie("XSRF-TOKEN");

        assertNotNull(csrfCookie);

        String csrfToken = JsonPath.read(
                csrfResult.getResponse().getContentAsString(),
                "$.token"
        );

        assertNotNull(csrfToken);
        assertFalse(csrfToken.isBlank());

        // Login using the actual CSRF cookie and header
        MvcResult loginResult = mockMvc.perform(
                        post("/api/auth/login")
                                .cookie(csrfCookie)
                                .header(
                                        "X-XSRF-TOKEN",
                                        csrfToken
                                )
                                .contentType("application/json")
                                .content("""
                                        {
                                            "username": "test_owner_login",
                                            "password": "TestOwnerPassword123!"
                                        }
                                        """)
                )
                .andReturn();

        MockHttpSession session =
                (MockHttpSession) loginResult
                        .getRequest()
                        .getSession(false);

        try {

            status().isOk().match(loginResult);

            jsonPath("$.username")
                    .value(username)
                    .match(loginResult);

            jsonPath("$.message")
                    .value("Login successful")
                    .match(loginResult);

            assertNotNull(session);

        } finally {

            // Remove test session from the shared registry
            if (session != null && !session.isInvalid()) {

                sessionRegistry.removeSessionInformation(
                        session.getId()
                );

                session.invalidate();
            }
        }
    }
}
