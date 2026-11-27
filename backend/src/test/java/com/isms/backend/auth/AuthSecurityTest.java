
package com.isms.backend.auth;

import com.isms.backend.user.Role;
import com.isms.backend.user.User;
import com.isms.backend.user.UserRepository;
import com.jayway.jsonpath.JsonPath;

import jakarta.servlet.http.Cookie;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;

import org.springframework.mock.web.MockHttpSession;
import org.springframework.security.core.session.SessionInformation;
import org.springframework.security.core.session.SessionRegistry;
import org.springframework.security.crypto.password.PasswordEncoder;

import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;
import org.springframework.test.web.servlet.request.RequestPostProcessor;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
class AuthSecurityTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Autowired
    private SessionRegistry sessionRegistry;

    private String username;

    private static final String PASSWORD =
            "SecurityTestPassword123!";

    private User testUser;

    private final List<String> sessionIds =
            new ArrayList<>();

    // Create a separate test user before each test
    @BeforeEach
    void setUp() {

        username = "security_" + UUID.randomUUID();

        testUser = new User(
                "Security Test User",
                username,
                passwordEncoder.encode(PASSWORD),
                Role.STAFF
        );

        testUser = userRepository.saveAndFlush(testUser);
    }

    // Remove test sessions and test user after each test
    @AfterEach
    void cleanUp() {

        for (String sessionId : sessionIds) {

            sessionRegistry.removeSessionInformation(
                    sessionId
            );
        }

        sessionIds.clear();

        if (testUser != null && testUser.getId() != null) {

            userRepository.deleteById(testUser.getId());
        }
    }

    // Helper: Retrieve a real CSRF token without a session
    private RequestPostProcessor realCsrf()
            throws Exception {

        return realCsrf(null);
    }

    // Helper: Retrieve and submit a real CSRF token
    private RequestPostProcessor realCsrf(
            MockHttpSession session)
            throws Exception {

        var request = get("/api/auth/csrf");

        if (session != null) {

            request.session(session);
        }

        MvcResult result = mockMvc.perform(request)
                .andExpect(status().isOk())
                .andExpect(
                        cookie().exists("XSRF-TOKEN")
                )
                .andExpect(
                        jsonPath("$.headerName")
                                .value("X-XSRF-TOKEN")
                )
                .andReturn();

        Cookie csrfCookie = result
                .getResponse()
                .getCookie("XSRF-TOKEN");

        assertNotNull(csrfCookie);

        String token = JsonPath.read(
                result.getResponse().getContentAsString(),
                "$.token"
        );

        assertNotNull(token);
        assertFalse(token.isBlank());

        return httpRequest -> {

            httpRequest.setCookies(csrfCookie);

            httpRequest.addHeader(
                    "X-XSRF-TOKEN",
                    token
            );

            return httpRequest;
        };
    }

    // Helper: Generate login request body
    private String loginBody(
            String username,
            String password) {

        return """
                {
                    "username": "%s",
                    "password": "%s"
                }
                """.formatted(username, password);
    }

    // Helper: Perform successful login
    private MockHttpSession loginSuccessfully()
            throws Exception {

        MvcResult result = mockMvc.perform(
                        post("/api/auth/login")
                                .with(realCsrf())
                                .contentType("application/json")
                                .content(
                                        loginBody(
                                                username,
                                                PASSWORD
                                        )
                                )
                )
                .andExpect(status().isOk())
                .andReturn();

        MockHttpSession session =
                (MockHttpSession) result
                        .getRequest()
                        .getSession(false);

        assertNotNull(session);

        sessionIds.add(session.getId());

        return session;
    }

    // AT-01: Valid credentials
    @Test
    void shouldLoginWithValidCredentials()
            throws Exception {

        MockHttpSession session = loginSuccessfully();

        assertNotNull(session);
    }

    // AT-02: Incorrect password
    @Test
    void shouldRejectIncorrectPassword()
            throws Exception {

        mockMvc.perform(
                        post("/api/auth/login")
                                .with(realCsrf())
                                .contentType("application/json")
                                .content(
                                        loginBody(
                                                username,
                                                "WrongPassword123!"
                                        )
                                )
                )
                .andExpect(status().isForbidden())
                .andExpect(content().contentTypeCompatibleWith("application/json"))
                .andExpect(jsonPath("$.timestamp").isNotEmpty())
                .andExpect(jsonPath("$.status").value(403))
                .andExpect(jsonPath("$.error").value("Forbidden"))
                .andExpect(jsonPath("$.message").value("Invalid username or password"))
                .andExpect(jsonPath("$.path").value("/api/auth/login"))
                .andExpect(jsonPath("$.errors").doesNotExist());
    }

    // AT-03: Unknown username
    @Test
    void shouldRejectUnknownUsername()
            throws Exception {

        mockMvc.perform(
                        post("/api/auth/login")
                                .with(realCsrf())
                                .contentType("application/json")
                                .content(
                                        loginBody(
                                                "unknown_" + UUID.randomUUID(),
                                                PASSWORD
                                        )
                                )
                )
                .andExpect(status().isForbidden())
                .andExpect(content().contentTypeCompatibleWith("application/json"))
                .andExpect(jsonPath("$.timestamp").isNotEmpty())
                .andExpect(jsonPath("$.status").value(403))
                .andExpect(jsonPath("$.error").value("Forbidden"))
                .andExpect(jsonPath("$.message").value("Invalid username or password"))
                .andExpect(jsonPath("$.path").value("/api/auth/login"))
                .andExpect(jsonPath("$.errors").doesNotExist());
    }

    // AT-04: Inactive account
    @Test
    void shouldRejectInactiveAccount()
            throws Exception {

        testUser.setActive(false);

        userRepository.saveAndFlush(testUser);

        mockMvc.perform(
                        post("/api/auth/login")
                                .with(realCsrf())
                                .contentType("application/json")
                                .content(
                                        loginBody(
                                                username,
                                                PASSWORD
                                        )
                                )
                )
                .andExpect(status().isForbidden())
                .andExpect(content().contentTypeCompatibleWith("application/json"))
                .andExpect(jsonPath("$.timestamp").isNotEmpty())
                .andExpect(jsonPath("$.status").value(403))
                .andExpect(jsonPath("$.error").value("Forbidden"))
                .andExpect(jsonPath("$.message").value("Invalid username or password"))
                .andExpect(jsonPath("$.path").value("/api/auth/login"))
                .andExpect(jsonPath("$.errors").doesNotExist());
    }

    // AT-05: Login without CSRF token
    @Test
    void shouldRejectLoginWithoutCsrfToken()
            throws Exception {

        mockMvc.perform(
                        post("/api/auth/login")
                                .contentType("application/json")
                                .content(
                                        loginBody(
                                                username,
                                                PASSWORD
                                        )
                                )
                )
                .andExpect(status().isForbidden())
                .andExpect(content().contentTypeCompatibleWith("application/json"))
                .andExpect(jsonPath("$.timestamp").isNotEmpty())
                .andExpect(jsonPath("$.status").value(403))
                .andExpect(jsonPath("$.error").value("Forbidden"))
                .andExpect(jsonPath("$.message").value("Invalid or missing CSRF token"))
                .andExpect(jsonPath("$.path").value("/api/auth/login"))
                .andExpect(jsonPath("$.errors").doesNotExist());
    }

    // AT-06: Session registration
    @Test
    void shouldRegisterAuthenticatedSession()
            throws Exception {

        MockHttpSession session = loginSuccessfully();

        SessionInformation information =
                sessionRegistry.getSessionInformation(
                        session.getId()
                );

        assertNotNull(information);

        assertFalse(information.isExpired());
    }

    // AT-07: Authenticated access
    @Test
    void shouldAccessCurrentUserAfterLogin()
            throws Exception {

        MockHttpSession session = loginSuccessfully();

        mockMvc.perform(
                        get("/api/auth/me")
                                .session(session)
                )
                .andExpect(status().isOk())
                .andExpect(
                        jsonPath("$.username").value(username)
                );
    }

    // AT-08: Successful logout
    @Test
    void shouldLogoutSuccessfully()
            throws Exception {

        MockHttpSession session = loginSuccessfully();

        mockMvc.perform(
                        post("/api/auth/logout")
                                .session(session)
                                .with(realCsrf(session))
                )
                .andExpect(status().isNoContent());

        assertTrue(session.isInvalid());
    }

    // AT-09: Session removal from registry
    @Test
    void shouldRemoveSessionFromRegistryAfterLogout()
            throws Exception {

        MockHttpSession session = loginSuccessfully();

        String sessionId = session.getId();

        assertNotNull(
                sessionRegistry.getSessionInformation(
                        sessionId
                )
        );

        mockMvc.perform(
                        post("/api/auth/logout")
                                .session(session)
                                .with(realCsrf(session))
                )
                .andExpect(status().isNoContent());

        assertNull(
                sessionRegistry.getSessionInformation(
                        sessionId
                )
        );
    }

    // AT-10: Expired session rejection
    @Test
    void shouldRejectExpiredSession()
            throws Exception {

        MockHttpSession session = loginSuccessfully();

        SessionInformation information =
                sessionRegistry.getSessionInformation(
                        session.getId()
                );

        assertNotNull(information);

        information.expireNow();

        mockMvc.perform(
                        get("/api/auth/me")
                                .session(session)
                )
                .andExpect(status().isForbidden())
                .andExpect(content().contentTypeCompatibleWith("application/json"))
                .andExpect(jsonPath("$.timestamp").isNotEmpty())
                .andExpect(jsonPath("$.status").value(403))
                .andExpect(jsonPath("$.error").value("Forbidden"))
                .andExpect(jsonPath("$.message").value("Session expired. Please login again."))
                .andExpect(jsonPath("$.path").value("/api/auth/me"))
                .andExpect(jsonPath("$.errors").doesNotExist());

        assertTrue(session.isInvalid());
    }

    // AT-11: Retrieve CSRF token
    @Test
    void shouldProvideCsrfToken()
            throws Exception {

        mockMvc.perform(
                        get("/api/auth/csrf")
                )
                .andExpect(status().isOk())
                .andExpect(
                        jsonPath("$.headerName")
                                .value("X-XSRF-TOKEN")
                )
                .andExpect(
                        jsonPath("$.token").isNotEmpty()
                )
                .andExpect(
                        cookie().exists("XSRF-TOKEN")
                );
    }

    // AT-12: Clear CSRF cookie after login
    @Test
    void shouldClearCsrfCookieAfterLogin()
            throws Exception {

        MvcResult loginResult = mockMvc.perform(
                        post("/api/auth/login")
                                .with(realCsrf())
                                .contentType("application/json")
                                .content(
                                        loginBody(
                                                username,
                                                PASSWORD
                                        )
                                )
                )
                .andExpect(status().isOk())
                .andReturn();

        MockHttpSession session =
                (MockHttpSession) loginResult
                        .getRequest()
                        .getSession(false);

        assertNotNull(session);

        sessionIds.add(session.getId());

        Cookie clearedCookie = loginResult
                .getResponse()
                .getCookie("XSRF-TOKEN");

        assertNotNull(clearedCookie);

        assertEquals(0, clearedCookie.getMaxAge());
    }

    // AT-13: Clear CSRF cookie after logout
    @Test
    void shouldClearCsrfCookieAfterLogout()
            throws Exception {

        MockHttpSession session = loginSuccessfully();

        mockMvc.perform(
                        post("/api/auth/logout")
                                .session(session)
                                .with(realCsrf(session))
                )
                .andExpect(status().isNoContent())
                .andExpect(
                        cookie().maxAge("XSRF-TOKEN", 0)
                );

        assertTrue(session.isInvalid());
    }

    // AT-14: Logout without CSRF token
    @Test
    void shouldRejectLogoutWithoutCsrfToken()
            throws Exception {

        MockHttpSession session = loginSuccessfully();

        mockMvc.perform(
                        post("/api/auth/logout")
                                .session(session)
                )
                .andExpect(status().isForbidden())
                .andExpect(content().contentTypeCompatibleWith("application/json"))
                .andExpect(jsonPath("$.timestamp").isNotEmpty())
                .andExpect(jsonPath("$.status").value(403))
                .andExpect(jsonPath("$.error").value("Forbidden"))
                .andExpect(jsonPath("$.message").value("Invalid or missing CSRF token"))
                .andExpect(jsonPath("$.path").value("/api/auth/logout"))
                .andExpect(jsonPath("$.errors").doesNotExist());

        assertFalse(session.isInvalid());
    }

    @Test
        void shouldReturnStandardErrorForUnauthorizedRole()
                throws Exception {

        MockHttpSession session = loginSuccessfully();

        mockMvc.perform(
                        get("/api/users")
                                .session(session)
                )
                .andExpect(status().isForbidden())
                .andExpect(content().contentTypeCompatibleWith("application/json"))
                .andExpect(jsonPath("$.timestamp").isNotEmpty())
                .andExpect(jsonPath("$.status").value(403))
                .andExpect(jsonPath("$.error").value("Forbidden"))
                .andExpect(jsonPath("$.message").value("Access denied"))
                .andExpect(jsonPath("$.path").value("/api/users"))
                .andExpect(jsonPath("$.errors").doesNotExist());

        assertFalse(session.isInvalid());
        }

        @Test
        void shouldReturnStandardErrorForInvalidCsrfToken()
                throws Exception {

        MvcResult csrfResult = mockMvc.perform(
                        get("/api/auth/csrf")
                )
                .andExpect(status().isOk())
                .andReturn();

        Cookie csrfCookie = csrfResult
                .getResponse()
                .getCookie("XSRF-TOKEN");

        assertNotNull(csrfCookie);

        mockMvc.perform(
                        post("/api/auth/login")
                                .cookie(csrfCookie)
                                .header("X-XSRF-TOKEN", "invalid-token")
                                .contentType("application/json")
                                .content(loginBody(username, PASSWORD))
                )
                .andExpect(status().isForbidden())
                .andExpect(content().contentTypeCompatibleWith("application/json"))
                .andExpect(jsonPath("$.timestamp").isNotEmpty())
                .andExpect(jsonPath("$.status").value(403))
                .andExpect(jsonPath("$.error").value("Forbidden"))
                .andExpect(jsonPath("$.message").value("Invalid or missing CSRF token"))
                .andExpect(jsonPath("$.path").value("/api/auth/login"))
                .andExpect(jsonPath("$.errors").doesNotExist());
        }

        @Test
        void shouldReturnStandardErrorForMalformedLoginJson()
                throws Exception {

        mockMvc.perform(
                        post("/api/auth/login")
                                .with(realCsrf())
                                .contentType("application/json")
                                .content("{\"username\":")
                )
                .andExpect(status().isBadRequest())
                .andExpect(content().contentTypeCompatibleWith("application/json"))
                .andExpect(jsonPath("$.timestamp").isNotEmpty())
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.error").value("Bad Request"))
                .andExpect(jsonPath("$.message").value("Invalid request body or field value"))
                .andExpect(jsonPath("$.path").value("/api/auth/login"))
                .andExpect(jsonPath("$.errors").doesNotExist());
        }
}
