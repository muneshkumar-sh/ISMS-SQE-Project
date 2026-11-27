
package com.isms.backend.user;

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
class AccountChangeIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Autowired
    private SessionRegistry sessionRegistry;

    private static final String PASSWORD =
            "AccountTestPassword123!";

    private static final String NEW_PASSWORD =
            "UpdatedPassword456!";

    private User owner;
    private User staff;

    private MockHttpSession ownerSession;

    private final List<Long> testUserIds =
            new ArrayList<>();

    private final List<MockHttpSession> testSessions =
            new ArrayList<>();

    private final List<String> sessionIds =
            new ArrayList<>();

    // Create independent test accounts
    @BeforeEach
    void setUp() throws Exception {

        owner = createTestUser("owner", Role.OWNER);

        staff = createTestUser("staff", Role.STAFF);

        ownerSession = loginSuccessfully(
                owner.getUsername(),
                PASSWORD
        );
    }

    // Remove test sessions and database records
    @AfterEach
    void cleanUp() {

        for (String sessionId : sessionIds) {

            sessionRegistry.removeSessionInformation(
                    sessionId
            );
        }

        for (MockHttpSession session : testSessions) {

            if (!session.isInvalid()) {

                session.invalidate();
            }
        }

        for (Long userId : testUserIds) {

            userRepository.deleteById(userId);
        }

        sessionIds.clear();
        testSessions.clear();
        testUserIds.clear();
    }

    // Helper: Create a unique database user
    private User createTestUser(
            String prefix,
            Role role) {

        User user = new User(
                "Integration Test " + prefix,
                "ac_" + prefix + "_" + UUID.randomUUID(),
                passwordEncoder.encode(PASSWORD),
                role
        );

        User savedUser =
                userRepository.saveAndFlush(user);

        testUserIds.add(savedUser.getId());

        return savedUser;
    }

    // Helper: Retrieve actual CSRF cookie and token
    private RequestPostProcessor realCsrf(
            MockHttpSession session)
            throws Exception {

        var request = get("/api/auth/csrf");

        if (session != null) {

            request.session(session);
        }

        MvcResult result = mockMvc.perform(request)
                .andExpect(status().isOk())
                .andExpect(cookie().exists("XSRF-TOKEN"))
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

    // Helper: Generate login JSON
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

    // Helper: Login and track the session
    private MockHttpSession loginSuccessfully(
            String username,
            String password)
            throws Exception {

        MvcResult result = mockMvc.perform(
                        post("/api/auth/login")
                                .with(realCsrf(null))
                                .contentType("application/json")
                                .content(
                                        loginBody(
                                                username,
                                                password
                                        )
                                )
                )
                .andExpect(status().isOk())
                .andExpect(
                        jsonPath("$.username").value(username)
                )
                .andReturn();

        MockHttpSession session =
                (MockHttpSession) result
                        .getRequest()
                        .getSession(false);

        assertNotNull(session);

        testSessions.add(session);
        sessionIds.add(session.getId());

        return session;
    }

    // Helper: Verify rejected authentication
    private void assertLoginRejected(
            String username,
            String password)
            throws Exception {

        mockMvc.perform(
                        post("/api/auth/login")
                                .with(realCsrf(null))
                                .contentType("application/json")
                                .content(
                                        loginBody(
                                                username,
                                                password
                                        )
                                )
                )
                .andExpect(status().isForbidden());
    }

    // Helper: Change staff password through OWNER API
    private void changeStaffPassword()
            throws Exception {

        mockMvc.perform(
                        put("/api/users/{id}", staff.getId())
                                .session(ownerSession)
                                .with(realCsrf(ownerSession))
                                .contentType("application/json")
                                .content("""
                                        {
                                            "fullName": "Integration Test staff",
                                            "role": "STAFF",
                                            "password": "%s"
                                        }
                                        """.formatted(NEW_PASSWORD))
                )
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.role").value("STAFF"));
    }

    // Helper: Change STAFF role to MANAGER
    private void changeStaffRole()
            throws Exception {

        mockMvc.perform(
                        put("/api/users/{id}", staff.getId())
                                .session(ownerSession)
                                .with(realCsrf(ownerSession))
                                .contentType("application/json")
                                .content("""
                                        {
                                            "fullName": "Integration Test staff",
                                            "role": "MANAGER"
                                        }
                                        """)
                )
                .andExpect(status().isOk())
                .andExpect(
                        jsonPath("$.role").value("MANAGER")
                );
    }

    // Helper: Activate or deactivate staff account
    private void updateStaffStatus(boolean active)
            throws Exception {

        mockMvc.perform(
                        patch(
                                "/api/users/{id}/status",
                                staff.getId()
                        )
                                .session(ownerSession)
                                .with(realCsrf(ownerSession))
                                .contentType("application/json")
                                .content("""
                                        {
                                            "active": %s
                                        }
                                        """.formatted(active))
                )
                .andExpect(status().isOk())
                .andExpect(
                        jsonPath("$.active").value(active)
                );
    }

    // Helper: Verify session is expired and rejected
    private void assertSessionExpired(
            MockHttpSession session)
            throws Exception {

        SessionInformation information =
                sessionRegistry.getSessionInformation(
                        session.getId()
                );

        assertNotNull(information);
        assertTrue(information.isExpired());

        mockMvc.perform(
                        get("/api/auth/me")
                                .session(session)
                )
                .andExpect(status().isForbidden())
                .andExpect(
                        jsonPath("$.message").value(
                                "Session expired. Please login again."
                        )
                );

        assertTrue(session.isInvalid());
    }

    // Helper: Verify session remains valid
    private void assertSessionActive(
            MockHttpSession session,
            String username)
            throws Exception {

        SessionInformation information =
                sessionRegistry.getSessionInformation(
                        session.getId()
                );

        assertNotNull(information);
        assertFalse(information.isExpired());
        assertFalse(session.isInvalid());

        mockMvc.perform(
                        get("/api/auth/me")
                                .session(session)
                )
                .andExpect(status().isOk())
                .andExpect(
                        jsonPath("$.username").value(username)
                );
    }

    // AC-01: Password change revokes all existing sessions
    @Test
    void shouldRevokeAllSessionsAfterPasswordChange()
            throws Exception {

        MockHttpSession firstSession = loginSuccessfully(
                staff.getUsername(),
                PASSWORD
        );

        MockHttpSession secondSession = loginSuccessfully(
                staff.getUsername(),
                PASSWORD
        );

        assertNotEquals(
                firstSession.getId(),
                secondSession.getId()
        );

        assertSessionActive(
                firstSession,
                staff.getUsername()
        );

        assertSessionActive(
                secondSession,
                staff.getUsername()
        );

        changeStaffPassword();

        assertSessionExpired(firstSession);
        assertSessionExpired(secondSession);
    }

    // AC-02: Old password must be rejected
    @Test
    void shouldRejectOldPasswordAfterPasswordChange()
            throws Exception {

        changeStaffPassword();

        assertLoginRejected(
                staff.getUsername(),
                PASSWORD
        );
    }

    // AC-03: New password must allow authentication
    @Test
    void shouldAcceptNewPasswordAfterPasswordChange()
            throws Exception {

        changeStaffPassword();

        MockHttpSession session = loginSuccessfully(
                staff.getUsername(),
                NEW_PASSWORD
        );

        assertSessionActive(
                session,
                staff.getUsername()
        );

        User updatedUser = userRepository
                .findById(staff.getId())
                .orElseThrow();

        assertTrue(
                passwordEncoder.matches(
                        NEW_PASSWORD,
                        updatedUser.getPasswordHash()
                )
        );

        assertNotEquals(
                NEW_PASSWORD,
                updatedUser.getPasswordHash()
        );
    }

    // AC-04: Role change revokes existing session
    @Test
    void shouldRevokeSessionAfterRoleChange()
            throws Exception {

        MockHttpSession session = loginSuccessfully(
                staff.getUsername(),
                PASSWORD
        );

        assertSessionActive(
                session,
                staff.getUsername()
        );

        changeStaffRole();

        assertSessionExpired(session);
    }

    // AC-05: New login receives updated role
    @Test
    void shouldReceiveUpdatedRoleAfterNewLogin()
            throws Exception {

        changeStaffRole();

        MockHttpSession session = loginSuccessfully(
                staff.getUsername(),
                PASSWORD
        );

        mockMvc.perform(
                        get("/api/auth/me")
                                .session(session)
                )
                .andExpect(status().isOk())
                .andExpect(
                        jsonPath("$.roles")
                                .value(
                                        org.hamcrest.Matchers.hasItem(
                                                "ROLE_MANAGER"
                                        )
                                )
                )
                .andExpect(
                        jsonPath("$.roles")
                                .value(
                                        org.hamcrest.Matchers.not(
                                                org.hamcrest.Matchers.hasItem(
                                                        "ROLE_STAFF"
                                                )
                                        )
                                )
                );
    }

    // AC-06: Deactivation revokes existing session
    @Test
    void shouldRevokeSessionAfterAccountDeactivation()
            throws Exception {

        MockHttpSession session = loginSuccessfully(
                staff.getUsername(),
                PASSWORD
        );

        assertSessionActive(
                session,
                staff.getUsername()
        );

        updateStaffStatus(false);

        assertSessionExpired(session);
    }

    // AC-07: Inactive account cannot login
    @Test
    void shouldRejectLoginAfterAccountDeactivation()
            throws Exception {

        updateStaffStatus(false);

        assertLoginRejected(
                staff.getUsername(),
                PASSWORD
        );
    }

    // AC-08: Reactivated account can login
    @Test
    void shouldAllowLoginAfterAccountReactivation()
            throws Exception {

        updateStaffStatus(false);

        assertLoginRejected(
                staff.getUsername(),
                PASSWORD
        );

        updateStaffStatus(true);

        MockHttpSession session = loginSuccessfully(
                staff.getUsername(),
                PASSWORD
        );

        assertSessionActive(
                session,
                staff.getUsername()
        );
    }

    // AC-09: Preserve unrelated users' sessions
    @Test
    void shouldPreserveOtherUsersSessions()
            throws Exception {

        User manager = createTestUser(
                "manager",
                Role.MANAGER
        );

        MockHttpSession managerSession = loginSuccessfully(
                manager.getUsername(),
                PASSWORD
        );

        MockHttpSession staffSession = loginSuccessfully(
                staff.getUsername(),
                PASSWORD
        );

        changeStaffPassword();

        assertSessionExpired(staffSession);

        assertSessionActive(
                managerSession,
                manager.getUsername()
        );

        assertSessionActive(
                ownerSession,
                owner.getUsername()
        );
    }

    // AC-10: Name-only update preserves existing session
    @Test
    void shouldPreserveSessionAfterNameOnlyUpdate()
            throws Exception {

        MockHttpSession session = loginSuccessfully(
                staff.getUsername(),
                PASSWORD
        );

        mockMvc.perform(
                        put("/api/users/{id}", staff.getId())
                                .session(ownerSession)
                                .with(realCsrf(ownerSession))
                                .contentType("application/json")
                                .content("""
                                        {
                                            "fullName": "Updated Staff Name",
                                            "role": "STAFF"
                                        }
                                        """)
                )
                .andExpect(status().isOk())
                .andExpect(
                        jsonPath("$.fullName")
                                .value("Updated Staff Name")
                );

        assertSessionActive(
                session,
                staff.getUsername()
        );
    }
}
