
package com.isms.backend.user;

import com.isms.backend.user.dto.UpdateUserRequest;
import com.isms.backend.user.dto.UpdateUserStatusRequest;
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

import org.springframework.transaction.PlatformTransactionManager;
import org.springframework.transaction.support.TransactionTemplate;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.hamcrest.Matchers.hasItem;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
class AccountRollbackIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private UserService userService;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Autowired
    private SessionRegistry sessionRegistry;

    @Autowired
    private PlatformTransactionManager transactionManager;

    private TransactionTemplate transactionTemplate;

    private static final String PASSWORD =
            "RollbackTestPassword123!";

    private static final String NEW_PASSWORD =
            "RollbackNewPassword456!";

    private User staff;

    private MockHttpSession staffSession;

    private final List<MockHttpSession> sessions =
            new ArrayList<>();

    private final List<String> sessionIds =
            new ArrayList<>();

    // Create a separate test user
    @BeforeEach
    void setUp() throws Exception {

        transactionTemplate =
                new TransactionTemplate(transactionManager);

        staff = new User(
                "Rollback Test Staff",
                "rollback_" + UUID.randomUUID(),
                passwordEncoder.encode(PASSWORD),
                Role.STAFF
        );

        staff = userRepository.saveAndFlush(staff);

        staffSession = loginSuccessfully(PASSWORD);
    }

    // Remove test sessions and database records
    @AfterEach
    void cleanUp() {

        for (String sessionId : sessionIds) {

            sessionRegistry.removeSessionInformation(
                    sessionId
            );
        }

        for (MockHttpSession session : sessions) {

            if (!session.isInvalid()) {

                session.invalidate();
            }
        }

        if (staff != null && staff.getId() != null) {

            userRepository.deleteById(staff.getId());
        }

        sessions.clear();
        sessionIds.clear();
    }

    // Helper: Login using actual CSRF token
    private MockHttpSession loginSuccessfully(
            String password)
            throws Exception {

        MvcResult csrfResult = mockMvc.perform(
                        get("/api/auth/csrf")
                )
                .andExpect(status().isOk())
                .andExpect(cookie().exists("XSRF-TOKEN"))
                .andExpect(
                        jsonPath("$.headerName")
                                .value("X-XSRF-TOKEN")
                )
                .andReturn();

        Cookie csrfCookie = csrfResult
                .getResponse()
                .getCookie("XSRF-TOKEN");

        assertNotNull(csrfCookie);

        String csrfToken = JsonPath.read(
                csrfResult.getResponse()
                        .getContentAsString(),
                "$.token"
        );

        assertNotNull(csrfToken);
        assertFalse(csrfToken.isBlank());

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
                                            "username": "%s",
                                            "password": "%s"
                                        }
                                        """.formatted(
                                                staff.getUsername(),
                                                password
                                        ))
                )
                .andExpect(status().isOk())
                .andExpect(
                        jsonPath("$.username")
                                .value(staff.getUsername())
                )
                .andReturn();

        MockHttpSession session =
                (MockHttpSession) loginResult
                        .getRequest()
                        .getSession(false);

        assertNotNull(session);

        sessions.add(session);
        sessionIds.add(session.getId());

        return session;
    }

    // Helper: Retrieve current database state
    private User getPersistedUser() {

        return userRepository
                .findById(staff.getId())
                .orElseThrow();
    }

    // Helper: Verify session registry state
    private SessionInformation getSessionInformation() {

        SessionInformation information =
                sessionRegistry.getSessionInformation(
                        staffSession.getId()
                );

        assertNotNull(information);

        return information;
    }

    // Helper: Verify existing session remains usable
    private void assertSessionPreserved()
            throws Exception {

        assertFalse(
                getSessionInformation().isExpired()
        );

        assertFalse(staffSession.isInvalid());

        mockMvc.perform(
                        get("/api/auth/me")
                                .session(staffSession)
                )
                .andExpect(status().isOk())
                .andExpect(
                        jsonPath("$.username")
                                .value(staff.getUsername())
                )
                .andExpect(
                        jsonPath("$.roles")
                                .value(hasItem("ROLE_STAFF"))
                );
    }

    // RB-01: Password rollback preserves session
    @Test
    void shouldPreservePasswordAndSessionAfterRollback()
            throws Exception {

        String originalHash =
                getPersistedUser().getPasswordHash();

        transactionTemplate.executeWithoutResult(status -> {

            userService.updateUser(
                    staff.getId(),
                    new UpdateUserRequest(
                            staff.getFullName(),
                            Role.STAFF,
                            NEW_PASSWORD
                    )
            );

            userRepository.flush();

            assertTrue(
                    passwordEncoder.matches(
                            NEW_PASSWORD,
                            getPersistedUser().getPasswordHash()
                    )
            );

            assertFalse(
                    getSessionInformation().isExpired()
            );

            status.setRollbackOnly();
        });

        User persistedUser = getPersistedUser();

        assertEquals(
                originalHash,
                persistedUser.getPasswordHash()
        );

        assertTrue(
                passwordEncoder.matches(
                        PASSWORD,
                        persistedUser.getPasswordHash()
                )
        );

        assertFalse(
                passwordEncoder.matches(
                        NEW_PASSWORD,
                        persistedUser.getPasswordHash()
                )
        );

        assertSessionPreserved();

        loginSuccessfully(PASSWORD);
    }

    // RB-02: Role rollback preserves session
    @Test
    void shouldPreserveRoleAndSessionAfterRollback()
            throws Exception {

        transactionTemplate.executeWithoutResult(status -> {

            userService.updateUser(
                    staff.getId(),
                    new UpdateUserRequest(
                            staff.getFullName(),
                            Role.MANAGER,
                            null
                    )
            );

            userRepository.flush();

            assertEquals(
                    Role.MANAGER,
                    getPersistedUser().getRole()
            );

            assertFalse(
                    getSessionInformation().isExpired()
            );

            status.setRollbackOnly();
        });

        assertEquals(
                Role.STAFF,
                getPersistedUser().getRole()
        );

        assertSessionPreserved();
    }

    // RB-03: Deactivation rollback preserves account
    @Test
    void shouldPreserveActiveAccountAfterRollback()
            throws Exception {

        transactionTemplate.executeWithoutResult(status -> {

            userService.updateUserStatus(
                    staff.getId(),
                    new UpdateUserStatusRequest(false)
            );

            userRepository.flush();

            assertFalse(
                    getPersistedUser().isActive()
            );

            assertFalse(
                    getSessionInformation().isExpired()
            );

            status.setRollbackOnly();
        });

        assertTrue(
                getPersistedUser().isActive()
        );

        assertSessionPreserved();

        loginSuccessfully(PASSWORD);
    }

    // RB-04: Sessions expire only after actual commit
    @Test
    void shouldRevokeSessionOnlyAfterTransactionCommit()
            throws Exception {

        transactionTemplate.executeWithoutResult(status -> {

            userService.updateUserStatus(
                    staff.getId(),
                    new UpdateUserStatusRequest(false)
            );

            userRepository.flush();

            assertFalse(
                    getPersistedUser().isActive()
            );

            // Transaction has not committed yet
            assertFalse(
                    getSessionInformation().isExpired()
            );

            assertFalse(staffSession.isInvalid());
        });

        // Transaction has now committed
        assertFalse(
                getPersistedUser().isActive()
        );

        assertTrue(
                getSessionInformation().isExpired()
        );

        mockMvc.perform(
                        get("/api/auth/me")
                                .session(staffSession)
                )
                .andExpect(status().isForbidden())
                .andExpect(
                        jsonPath("$.message").value(
                                "Session expired. Please login again."
                        )
                );

        assertTrue(staffSession.isInvalid());
    }
}
