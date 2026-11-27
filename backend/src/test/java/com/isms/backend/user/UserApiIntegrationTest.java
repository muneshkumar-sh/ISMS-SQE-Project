
package com.isms.backend.user;

import com.jayway.jsonpath.JsonPath;

import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;

import java.util.stream.Stream;

import jakarta.servlet.http.Cookie;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;

import org.springframework.mock.web.MockHttpSession;

import org.springframework.security.core.session.SessionRegistry;
import org.springframework.security.crypto.password.PasswordEncoder;

import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;
import org.springframework.test.web.servlet.request.RequestPostProcessor;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
class UserApiIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Autowired
    private SessionRegistry sessionRegistry;

    private static final String PASSWORD =
            "UserApiPassword123!";

    private static final String NEW_PASSWORD =
            "UpdatedApiPassword456!";

    private User owner;
    private User staff;

    private MockHttpSession ownerSession;

    private final List<String> testUsernames =
            new ArrayList<>();

    private final List<MockHttpSession> testSessions =
            new ArrayList<>();

    private final List<String> sessionIds =
            new ArrayList<>();

    // ==============================
    // TEST SETUP
    // ==============================

    @BeforeEach
    void setUp() throws Exception {

        owner = createTestUser("owner", Role.OWNER);

        staff = createTestUser("staff", Role.STAFF);

        ownerSession = loginSuccessfully(
                owner.getUsername(),
                PASSWORD
        );
    }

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

        for (String username : testUsernames) {

            userRepository.findByUsername(username)
                    .ifPresent(userRepository::delete);
        }

        sessionIds.clear();
        testSessions.clear();
        testUsernames.clear();
    }

    // ==============================
    // HELPER METHODS
    // ==============================

    private String uniqueUsername(String prefix) {

        String username =
                "api_" + prefix + "_" + UUID.randomUUID();

        testUsernames.add(username);

        return username;
    }

    private User createTestUser(
            String prefix,
            Role role) {

        User user = new User(
                "API Test " + prefix,
                uniqueUsername(prefix),
                passwordEncoder.encode(PASSWORD),
                role
        );

        return userRepository.saveAndFlush(user);
    }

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

        Cookie csrfCookie = result.getResponse()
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

    private MockHttpSession loginSuccessfully(
            String username,
            String password)
            throws Exception {

        MvcResult result = mockMvc.perform(
                        post("/api/auth/login")
                                .with(realCsrf(null))
                                .contentType("application/json")
                                .content("""
                                        {
                                            "username": "%s",
                                            "password": "%s"
                                        }
                                        """.formatted(
                                                username,
                                                password
                                        ))
                )
                .andExpect(status().isOk())
                .andExpect(
                        jsonPath("$.username")
                                .value(username)
                )
                .andReturn();

        MockHttpSession session =
                (MockHttpSession) result.getRequest()
                        .getSession(false);

        assertNotNull(session);

        testSessions.add(session);
        sessionIds.add(session.getId());

        return session;
    }

    private String createUserBody(
            String fullName,
            String username,
            String password,
            Role role) {

        return """
                {
                    "fullName": "%s",
                    "username": "%s",
                    "password": "%s",
                    "role": "%s"
                }
                """.formatted(
                        fullName,
                        username,
                        password,
                        role.name()
                );
    }

    private void assertSafeUserResponse(
            Map<String, Object> response) {

        assertEquals(
                Set.of(
                        "id",
                        "fullName",
                        "username",
                        "role",
                        "active",
                        "createdAt"
                ),
                response.keySet()
        );

        assertFalse(response.containsKey("password"));

        assertFalse(response.containsKey("passwordHash"));
    }

    // ==============================
    // API-01: CREATE STAFF
    // ==============================

    @Test
    void shouldCreateStaffAccountThroughApi()
            throws Exception {

        String username = uniqueUsername("new_staff");

        MvcResult result = mockMvc.perform(
                        post("/api/users")
                                .session(ownerSession)
                                .with(realCsrf(ownerSession))
                                .contentType("application/json")
                                .content(createUserBody(
                                        "New Staff",
                                        username,
                                        PASSWORD,
                                        Role.STAFF
                                ))
                )
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").isNumber())
                .andExpect(
                        jsonPath("$.fullName")
                                .value("New Staff")
                )
                .andExpect(
                        jsonPath("$.username")
                                .value(username)
                )
                .andExpect(
                        jsonPath("$.role").value("STAFF")
                )
                .andExpect(
                        jsonPath("$.active").value(true)
                )
                .andExpect(
                        jsonPath("$.createdAt").exists()
                )
                .andExpect(
                        jsonPath("$.password").doesNotExist()
                )
                .andExpect(
                        jsonPath("$.passwordHash").doesNotExist()
                )
                .andReturn();

        User savedUser = userRepository
                .findByUsername(username)
                .orElseThrow();

        Number responseId = JsonPath.read(
                result.getResponse().getContentAsString(),
                "$.id"
        );

        assertEquals(
                savedUser.getId().longValue(),
                responseId.longValue()
        );

        assertEquals(Role.STAFF, savedUser.getRole());

        assertTrue(savedUser.isActive());

        assertNotEquals(
                PASSWORD,
                savedUser.getPasswordHash()
        );

        assertTrue(
                passwordEncoder.matches(
                        PASSWORD,
                        savedUser.getPasswordHash()
                )
        );
    }

    // ==============================
    // API-02: CREATE MANAGER
    // ==============================

    @Test
    void shouldCreateManagerAccountThroughApi()
            throws Exception {

        String username = uniqueUsername("new_manager");

        mockMvc.perform(
                        post("/api/users")
                                .session(ownerSession)
                                .with(realCsrf(ownerSession))
                                .contentType("application/json")
                                .content(createUserBody(
                                        "New Manager",
                                        username,
                                        PASSWORD,
                                        Role.MANAGER
                                ))
                )
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").isNumber())
                .andExpect(
                        jsonPath("$.fullName")
                                .value("New Manager")
                )
                .andExpect(
                        jsonPath("$.username")
                                .value(username)
                )
                .andExpect(
                        jsonPath("$.role").value("MANAGER")
                )
                .andExpect(
                        jsonPath("$.active").value(true)
                )
                .andExpect(
                        jsonPath("$.passwordHash").doesNotExist()
                );

        User savedUser = userRepository
                .findByUsername(username)
                .orElseThrow();

        assertEquals(Role.MANAGER, savedUser.getRole());

        assertTrue(savedUser.isActive());

        assertTrue(
                passwordEncoder.matches(
                        PASSWORD,
                        savedUser.getPasswordHash()
                )
        );
    }

    // ==============================
    // API-03: RETRIEVE ALL USERS
    // ==============================

    @Test
    void shouldRetrieveAllUsersThroughApi()
            throws Exception {

        User manager = createTestUser(
                "manager",
                Role.MANAGER
        );

        MvcResult result = mockMvc.perform(
                        get("/api/users")
                                .session(ownerSession)
                )
                .andExpect(status().isOk())
                .andExpect(jsonPath("$").isArray())
                .andReturn();

        List<Map<String, Object>> users = JsonPath.read(
                result.getResponse().getContentAsString(),
                "$"
        );

        List<String> usernames = users.stream()
                .map(user -> (String) user.get("username"))
                .toList();

        assertTrue(
                usernames.contains(owner.getUsername())
        );

        assertTrue(
                usernames.contains(staff.getUsername())
        );

        assertTrue(
                usernames.contains(manager.getUsername())
        );

        List<Long> ids = users.stream()
                .map(user ->
                        ((Number) user.get("id")).longValue()
                )
                .toList();

        List<Long> sortedIds = ids.stream()
                .sorted()
                .toList();

        assertEquals(sortedIds, ids);

        for (Map<String, Object> user : users) {

            assertSafeUserResponse(user);
        }
    }

    // ==============================
    // API-04: RETRIEVE USER BY ID
    // ==============================

    @Test
    void shouldRetrieveUserByIdThroughApi()
            throws Exception {

        mockMvc.perform(
                        get("/api/users/{id}", staff.getId())
                                .session(ownerSession)
                )
                .andExpect(status().isOk())
                .andExpect(
                        jsonPath("$.id")
                                .value(staff.getId().longValue())
                )
                .andExpect(
                        jsonPath("$.fullName")
                                .value(staff.getFullName())
                )
                .andExpect(
                        jsonPath("$.username")
                                .value(staff.getUsername())
                )
                .andExpect(
                        jsonPath("$.role").value("STAFF")
                )
                .andExpect(
                        jsonPath("$.active").value(true)
                )
                .andExpect(
                        jsonPath("$.createdAt").exists()
                )
                .andExpect(
                        jsonPath("$.password").doesNotExist()
                )
                .andExpect(
                        jsonPath("$.passwordHash").doesNotExist()
                );
    }

    // ==============================
    // API-05: UPDATE USER
    // ==============================

    @Test
    void shouldUpdateUserThroughApi()
            throws Exception {

        String originalHash = staff.getPasswordHash();

        mockMvc.perform(
                        put("/api/users/{id}", staff.getId())
                                .session(ownerSession)
                                .with(realCsrf(ownerSession))
                                .contentType("application/json")
                                .content("""
                                        {
                                            "fullName": "Updated Staff",
                                            "role": "MANAGER",
                                            "password": "%s"
                                        }
                                        """.formatted(
                                                NEW_PASSWORD
                                        ))
                )
                .andExpect(status().isOk())
                .andExpect(
                        jsonPath("$.fullName")
                                .value("Updated Staff")
                )
                .andExpect(
                        jsonPath("$.username")
                                .value(staff.getUsername())
                )
                .andExpect(
                        jsonPath("$.role").value("MANAGER")
                )
                .andExpect(
                        jsonPath("$.active").value(true)
                )
                .andExpect(
                        jsonPath("$.passwordHash").doesNotExist()
                );

        User updatedUser = userRepository
                .findById(staff.getId())
                .orElseThrow();

        assertEquals(
                "Updated Staff",
                updatedUser.getFullName()
        );

        assertEquals(
                Role.MANAGER,
                updatedUser.getRole()
        );

        assertEquals(
                staff.getUsername(),
                updatedUser.getUsername()
        );

        assertNotEquals(
                originalHash,
                updatedUser.getPasswordHash()
        );

        assertNotEquals(
                NEW_PASSWORD,
                updatedUser.getPasswordHash()
        );

        assertTrue(
                passwordEncoder.matches(
                        NEW_PASSWORD,
                        updatedUser.getPasswordHash()
                )
        );
    }

    // ==============================
    // API-06: DEACTIVATE USER
    // ==============================

    @Test
    void shouldDeactivateUserThroughApi()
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
                                            "active": false
                                        }
                                        """)
                )
                .andExpect(status().isOk())
                .andExpect(
                        jsonPath("$.active").value(false)
                )
                .andExpect(
                        jsonPath("$.username")
                                .value(staff.getUsername())
                )
                .andExpect(
                        jsonPath("$.role").value("STAFF")
                );

        User updatedUser = userRepository
                .findById(staff.getId())
                .orElseThrow();

        assertFalse(updatedUser.isActive());

        assertEquals(
                staff.getPasswordHash(),
                updatedUser.getPasswordHash()
        );
    }

    // ==============================
    // API-07: REACTIVATE USER
    // ==============================

    @Test
    void shouldReactivateUserThroughApi()
            throws Exception {

        staff.setActive(false);

        userRepository.saveAndFlush(staff);

        assertFalse(
                userRepository.findById(staff.getId())
                        .orElseThrow()
                        .isActive()
        );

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
                                            "active": true
                                        }
                                        """)
                )
                .andExpect(status().isOk())
                .andExpect(
                        jsonPath("$.active").value(true)
                )
                .andExpect(
                        jsonPath("$.username")
                                .value(staff.getUsername())
                )
                .andExpect(
                        jsonPath("$.role").value("STAFF")
                );

        User updatedUser = userRepository
                .findById(staff.getId())
                .orElseThrow();

        assertTrue(updatedUser.isActive());

        assertEquals(
                staff.getPasswordHash(),
                updatedUser.getPasswordHash()
        );
    }

    // ==============================
    // API-08: SENSITIVE DATA EXPOSURE
    // ==============================

    @Test
    void shouldNeverExposeSensitiveUserFields()
            throws Exception {

        MvcResult singleResult = mockMvc.perform(
                        get("/api/users/{id}", staff.getId())
                                .session(ownerSession)
                )
                .andExpect(status().isOk())
                .andReturn();

        String singleResponse = singleResult
                .getResponse()
                .getContentAsString();

        Map<String, Object> user = JsonPath.read(
                singleResponse,
                "$"
        );

        assertSafeUserResponse(user);

        assertFalse(singleResponse.contains(PASSWORD));

        assertFalse(
                singleResponse.contains(
                        staff.getPasswordHash()
                )
        );

        MvcResult listResult = mockMvc.perform(
                        get("/api/users")
                                .session(ownerSession)
                )
                .andExpect(status().isOk())
                .andReturn();

        String listResponse = listResult
                .getResponse()
                .getContentAsString();

        List<Map<String, Object>> users = JsonPath.read(
                listResponse,
                "$"
        );

        assertFalse(users.isEmpty());

        for (Map<String, Object> response : users) {

            assertSafeUserResponse(response);
        }

        assertFalse(listResponse.contains(PASSWORD));

        assertFalse(
                listResponse.contains(
                        staff.getPasswordHash()
                )
        );

        assertFalse(
                listResponse.contains(
                        owner.getPasswordHash()
                )
        );
    }

    // ======================================
    // PHASE 7B: CREATE USER VALIDATION TESTS
    // ======================================

    static Stream<Arguments> invalidCreateRequests() {

        String validPassword = "UserApiPassword123!";

        return Stream.of(

            // Missing full name
            Arguments.of(
                """
                {
                    "username": "validation_user",
                    "password": "UserApiPassword123!",
                    "role": "STAFF"
                }
                """,
                "fullName"
            ),

            // Blank full name
            Arguments.of(
                """
                {
                    "fullName": "",
                    "username": "validation_user",
                    "password": "UserApiPassword123!",
                    "role": "STAFF"
                }
                """,
                "fullName"
            ),

            // Full name exceeds 100 characters
            Arguments.of(
                """
                {
                    "fullName": "%s",
                    "username": "validation_user",
                    "password": "UserApiPassword123!",
                    "role": "STAFF"
                }
                """.formatted("A".repeat(101)),
                "fullName"
            ),

            // Missing username
            Arguments.of(
                """
                {
                    "fullName": "Validation User",
                    "password": "UserApiPassword123!",
                    "role": "STAFF"
                }
                """,
                "username"
            ),

            // Blank username
            Arguments.of(
                """
                {
                    "fullName": "Validation User",
                    "username": "",
                    "password": "UserApiPassword123!",
                    "role": "STAFF"
                }
                """,
                "username"
            ),

            // Username exceeds 100 characters
            Arguments.of(
                """
                {
                    "fullName": "Validation User",
                    "username": "%s",
                    "password": "UserApiPassword123!",
                    "role": "STAFF"
                }
                """.formatted("U".repeat(101)),
                "username"
            ),

            // Missing password
            Arguments.of(
                """
                {
                    "fullName": "Validation User",
                    "username": "validation_user",
                    "role": "STAFF"
                }
                """,
                "password"
            ),

            // Blank password
            Arguments.of(
                """
                {
                    "fullName": "Validation User",
                    "username": "validation_user",
                    "password": "",
                    "role": "STAFF"
                }
                """,
                "password"
            ),

            // Password below minimum length
            Arguments.of(
                """
                {
                    "fullName": "Validation User",
                    "username": "validation_user",
                    "password": "12345678901",
                    "role": "STAFF"
                }
                """,
                "password"
            ),

            // Password above maximum length
            Arguments.of(
                """
                {
                    "fullName": "Validation User",
                    "username": "validation_user",
                    "password": "%s",
                    "role": "STAFF"
                }
                """.formatted("P".repeat(73)),
                "password"
            ),

            // Missing role
            Arguments.of(
                """
                {
                    "fullName": "Validation User",
                    "username": "validation_user",
                    "password": "UserApiPassword123!"
                }
                """,
                "role"
            )
        );
    }

    @ParameterizedTest
    @MethodSource("invalidCreateRequests")
    void shouldRejectInvalidCreateRequests(
            String requestBody,
            String expectedField
    ) throws Exception {

        long usersBefore = userRepository.count();

        mockMvc.perform(
                post("/api/users")
                        .session(ownerSession)
                        .with(realCsrf(ownerSession))
                        .contentType("application/json")
                        .content(requestBody)
        )
        .andExpect(status().isBadRequest())
        .andExpect(
                jsonPath("$.message")
                        .value("Validation failed")
        )
        .andExpect(
                jsonPath("$.errors." + expectedField)
                        .exists()
        );

        // Invalid requests must not create database records.
        assertEquals(
                usersBefore,
                userRepository.count()
        );
    }

        // ======================================
        // PHASE 7B.2: UPDATE REQUEST VALIDATION
        // ======================================

        static Stream<Arguments> invalidUpdateRequests() {

        return Stream.of(

                // VAL-12: Missing full name
                Arguments.of(
                """
                {
                        "role": "MANAGER"
                }
                """,
                "fullName",
                "Validation failed"
                ),

                // VAL-13: Blank full name
                Arguments.of(
                """
                {
                        "fullName": "",
                        "role": "MANAGER"
                }
                """,
                "fullName",
                "Validation failed"
                ),

                // VAL-14: Full name exceeds maximum length
                Arguments.of(
                """
                {
                        "fullName": "%s",
                        "role": "MANAGER"
                }
                """.formatted("A".repeat(101)),
                "fullName",
                "Validation failed"
                ),

                // VAL-15: Missing role
                Arguments.of(
                """
                {
                        "fullName": "Updated User"
                }
                """,
                "role",
                "Validation failed"
                ),

                // VAL-16: Password below minimum length
                Arguments.of(
                """
                {
                        "fullName": "Updated User",
                        "role": "MANAGER",
                        "password": "%s"
                }
                """.formatted("P".repeat(11)),
                "password",
                "Validation failed"
                ),

                // VAL-17: Password above maximum length
                Arguments.of(
                """
                {
                        "fullName": "Updated User",
                        "role": "MANAGER",
                        "password": "%s"
                }
                """.formatted("P".repeat(73)),
                "password",
                "Validation failed"
                ),

                // VAL-18: Empty password
                Arguments.of(
                """
                {
                        "fullName": "Updated User",
                        "role": "MANAGER",
                        "password": ""
                }
                """,
                "password",
                "Validation failed"
                ),

                // VAL-19: Password containing only spaces
                Arguments.of(
                """
                {
                        "fullName": "Updated User",
                        "role": "MANAGER",
                        "password": "%s"
                }
                """.formatted(" ".repeat(12)),
                null,
                "Password must contain at least 12 characters"
                )
        );
        }

        @ParameterizedTest
        @MethodSource("invalidUpdateRequests")
        void shouldRejectInvalidUpdateRequests(
                String requestBody,
                String expectedField,
                String expectedMessage
        ) throws Exception {

        User originalUser = userRepository
                .findById(staff.getId())
                .orElseThrow();

        long usersBefore = userRepository.count();

        var result = mockMvc.perform(
                put("/api/users/{id}", staff.getId())
                        .session(ownerSession)
                        .with(realCsrf(ownerSession))
                        .contentType("application/json")
                        .content(requestBody)
        )
        .andExpect(status().isBadRequest())
        .andExpect(
                jsonPath("$.message")
                        .value(expectedMessage)
        );

        if (expectedField != null) {

                result.andExpect(
                        jsonPath("$.errors." + expectedField)
                                .exists()
                );

        } else {

                result.andExpect(
                        jsonPath("$.errors").doesNotExist()
                );
        }

        User unchangedUser = userRepository
                .findById(staff.getId())
                .orElseThrow();

        assertAll(
                () -> assertEquals(
                        originalUser.getFullName(),
                        unchangedUser.getFullName()
                ),

                () -> assertEquals(
                        originalUser.getUsername(),
                        unchangedUser.getUsername()
                ),

                () -> assertEquals(
                        originalUser.getRole(),
                        unchangedUser.getRole()
                ),

                () -> assertEquals(
                        originalUser.getPasswordHash(),
                        unchangedUser.getPasswordHash()
                ),

                () -> assertEquals(
                        originalUser.isActive(),
                        unchangedUser.isActive()
                ),

                () -> assertEquals(
                        originalUser.getCreatedAt(),
                        unchangedUser.getCreatedAt()
                ),

                () -> assertEquals(
                        usersBefore,
                        userRepository.count()
                )
        );
        }

        // ======================================
        // ACCOUNT STATUS VALIDATION
        // ======================================

        static Stream<String> invalidStatusRequests() {
        return Stream.of(
                "{}",
                "{\"active\": null}"
        );
        }

        @ParameterizedTest
        @MethodSource("invalidStatusRequests")
        void shouldRejectInvalidStatusRequests(
                String requestBody
        ) throws Exception {

        mockMvc.perform(
                patch("/api/users/{id}/status", staff.getId())
                        .session(ownerSession)
                        .with(realCsrf(ownerSession))
                        .contentType("application/json")
                        .content(requestBody)
        )
        .andExpect(status().isBadRequest())
        .andExpect(jsonPath("$.message")
                .value("Validation failed"))
        .andExpect(jsonPath("$.errors.active")
                .value("Account status is required"));

        User unchangedUser = userRepository
                .findById(staff.getId())
                .orElseThrow();

        assertEquals(staff.isActive(), unchangedUser.isActive());
        assertEquals(staff.getPasswordHash(),
                unchangedUser.getPasswordHash());
        }

        // ======================================
        // INVALID JSON AND ROLE VALIDATION
        // ======================================

        static Stream<String> invalidJsonRequests() {
        return Stream.of(
                "{\"fullName\":",
                """
                {
                        "fullName": "Invalid Role User",
                        "username": "invalid_role_user",
                        "password": "UserApiPassword123!",
                        "role": "ADMIN"
                }
                """
        );
        }

        @ParameterizedTest
        @MethodSource("invalidJsonRequests")
        void shouldRejectInvalidJsonRequests(
                String requestBody
        ) throws Exception {

        long usersBefore = userRepository.count();

        mockMvc.perform(
                post("/api/users")
                        .session(ownerSession)
                        .with(realCsrf(ownerSession))
                        .contentType("application/json")
                        .content(requestBody)
        )
        .andExpect(status().isBadRequest())
        .andExpect(jsonPath("$.message")
                .value("Invalid request body or field value"));

        assertEquals(usersBefore, userRepository.count());
        }

        // ======================================
        // VALID BOUNDARY VALUES
        // ======================================

        static Stream<Arguments> validBoundaryValues() {

        return Stream.of(
                // Full name length, username length, password length
                Arguments.of(99, 60, 20),
                Arguments.of(100, 60, 20),
                Arguments.of(20, 99, 20),
                Arguments.of(20, 100, 20),
                Arguments.of(20, 60, 12),
                Arguments.of(20, 60, 13),
                Arguments.of(20, 60, 71),
                Arguments.of(20, 60, 72)
        );
        }

        @ParameterizedTest
        @MethodSource("validBoundaryValues")
        void shouldAcceptValidBoundaryValues(
                int fullNameLength,
                int usernameLength,
                int passwordLength
        ) throws Exception {

        String fullName = "N".repeat(fullNameLength);

        String prefix = "bva_" + UUID.randomUUID();

        String username = prefix
                + "u".repeat(usernameLength - prefix.length());

        testUsernames.add(username);

        String password = "P".repeat(passwordLength);

        mockMvc.perform(
                post("/api/users")
                        .session(ownerSession)
                        .with(realCsrf(ownerSession))
                        .contentType("application/json")
                        .content(createUserBody(
                                fullName,
                                username,
                                password,
                                Role.STAFF
                        ))
        )
        .andExpect(status().isCreated())
        .andExpect(jsonPath("$.fullName").value(fullName))
        .andExpect(jsonPath("$.username").value(username))
        .andExpect(jsonPath("$.role").value("STAFF"))
        .andExpect(jsonPath("$.active").value(true))
        .andExpect(jsonPath("$.passwordHash").doesNotExist());

        User savedUser = userRepository
                .findByUsername(username)
                .orElseThrow();

        assertEquals(fullName, savedUser.getFullName());
        assertEquals(username, savedUser.getUsername());

        assertTrue(passwordEncoder.matches(
                password,
                savedUser.getPasswordHash()
        ));
        }

        // ======================================
        // UTF-8 PASSWORD BOUNDARIES
        // ======================================

        @Test
        void shouldRejectPasswordExceeding72Utf8Bytes()
                throws Exception {

        String username = uniqueUsername("utf8_invalid");

        // 36 two-byte characters + 1 ASCII character = 73 bytes
        String password = "\u00E9".repeat(36) + "a";

        long usersBefore = userRepository.count();

        mockMvc.perform(
                post("/api/users")
                        .session(ownerSession)
                        .with(realCsrf(ownerSession))
                        .contentType("application/json")
                        .content(createUserBody(
                                "UTF8 Test User",
                                username,
                                password,
                                Role.STAFF
                        ))
        )
        .andExpect(status().isBadRequest())
        .andExpect(jsonPath("$.message")
                .value("Password must not exceed 72 UTF-8 bytes"));

        assertTrue(userRepository.findByUsername(username).isEmpty());
        assertEquals(usersBefore, userRepository.count());
        }

        @Test
        void shouldAcceptPasswordWithExactly72Utf8Bytes()
                throws Exception {

        String username = uniqueUsername("utf8_valid");

        // 36 two-byte characters = 72 bytes
        String password = "\u00E9".repeat(36);

        mockMvc.perform(
                post("/api/users")
                        .session(ownerSession)
                        .with(realCsrf(ownerSession))
                        .contentType("application/json")
                        .content(createUserBody(
                                "UTF8 Test User",
                                username,
                                password,
                                Role.STAFF
                        ))
        )
        .andExpect(status().isCreated());

        User savedUser = userRepository
                .findByUsername(username)
                .orElseThrow();

        assertTrue(passwordEncoder.matches(
                password,
                savedUser.getPasswordHash()
        ));
        }

        // ======================================
        // PHASE 7C: AUTHORIZATION AND CSRF
        // ======================================

        static Stream<Arguments> unauthorizedAccessCases() {

        return Stream.of("STAFF", "MANAGER", "ANONYMOUS")
                .flatMap(actor ->
                        Stream.of(
                                "LIST",
                                "GET",
                                "CREATE",
                                "UPDATE",
                                "STATUS"
                        ).map(operation ->
                                Arguments.of(actor, operation)
                        )
                );
        }

        @ParameterizedTest
        @MethodSource("unauthorizedAccessCases")
        void shouldRejectUnauthorizedUserManagementAccess(
                String actor,
                String operation
        ) throws Exception {

        MockHttpSession session = null;

        if ("STAFF".equals(actor)) {

                session = loginSuccessfully(
                        staff.getUsername(),
                        PASSWORD
                );

        } else if ("MANAGER".equals(actor)) {

                User manager = createTestUser(
                        "manager",
                        Role.MANAGER
                );

                session = loginSuccessfully(
                        manager.getUsername(),
                        PASSWORD
                );
        }

        String username = uniqueUsername("unauthorized");

        long usersBefore = userRepository.count();

        var request = switch (operation) {

                case "LIST" -> get("/api/users");

                case "GET" -> get(
                        "/api/users/{id}", staff.getId()
                );

                case "CREATE" -> post("/api/users")
                        .contentType("application/json")
                        .content(createUserBody(
                                "Unauthorized User",
                                username,
                                PASSWORD,
                                Role.STAFF
                        ));

                case "UPDATE" -> put(
                        "/api/users/{id}", staff.getId()
                )
                        .contentType("application/json")
                        .content("""
                                {
                                "fullName": "Unauthorized Update",
                                "role": "MANAGER"
                                }
                                """);

                case "STATUS" -> patch(
                        "/api/users/{id}/status", staff.getId()
                )
                        .contentType("application/json")
                        .content("""
                                {"active": false}
                                """);

                default -> throw new IllegalArgumentException(
                        "Unknown operation"
                );
        };

        if (session != null) {
                request.session(session);
        }

        request.with(realCsrf(session));

        mockMvc.perform(request)
                .andExpect(status().isForbidden());

        User unchangedUser = userRepository
                .findById(staff.getId())
                .orElseThrow();

        assertAll(
                () -> assertEquals(
                        usersBefore,
                        userRepository.count()
                ),
                () -> assertEquals(
                        staff.getFullName(),
                        unchangedUser.getFullName()
                ),
                () -> assertEquals(
                        staff.getRole(),
                        unchangedUser.getRole()
                ),
                () -> assertEquals(
                        staff.isActive(),
                        unchangedUser.isActive()
                ),
                () -> assertEquals(
                        staff.getPasswordHash(),
                        unchangedUser.getPasswordHash()
                )
        );
        }

        static Stream<String> csrfProtectedOperations() {

        return Stream.of(
                "CREATE",
                "UPDATE",
                "STATUS"
        );
        }

        @ParameterizedTest
        @MethodSource("csrfProtectedOperations")
        void shouldRejectOwnerMutationWithoutCsrf(
                String operation
        ) throws Exception {

        String username = uniqueUsername("missing_csrf");

        long usersBefore = userRepository.count();

        var request = switch (operation) {

                case "CREATE" -> post("/api/users")
                        .contentType("application/json")
                        .content(createUserBody(
                                "CSRF Test User",
                                username,
                                PASSWORD,
                                Role.STAFF
                        ));

                case "UPDATE" -> put(
                        "/api/users/{id}", staff.getId()
                )
                        .contentType("application/json")
                        .content("""
                                {
                                "fullName": "CSRF Update",
                                "role": "MANAGER"
                                }
                                """);

                case "STATUS" -> patch(
                        "/api/users/{id}/status", staff.getId()
                )
                        .contentType("application/json")
                        .content("""
                                {"active": false}
                                """);

                default -> throw new IllegalArgumentException(
                        "Unknown operation"
                );
        };

        mockMvc.perform(request.session(ownerSession))
                .andExpect(status().isForbidden());

        User unchangedUser = userRepository
                .findById(staff.getId())
                .orElseThrow();

        assertAll(
                () -> assertEquals(
                        usersBefore,
                        userRepository.count()
                ),
                () -> assertEquals(
                        staff.getFullName(),
                        unchangedUser.getFullName()
                ),
                () -> assertEquals(
                        staff.getRole(),
                        unchangedUser.getRole()
                ),
                () -> assertEquals(
                        staff.isActive(),
                        unchangedUser.isActive()
                )
        );
        }

        // ======================================
        // PHASE 7D: BUSINESS RULES AND ERRORS
        // ======================================

        @Test
        void shouldRejectDuplicateUsernameThroughApi()
                throws Exception {

        long usersBefore = userRepository.count();

        mockMvc.perform(
                post("/api/users")
                        .session(ownerSession)
                        .with(realCsrf(ownerSession))
                        .contentType("application/json")
                        .content(createUserBody(
                                "Duplicate User",
                                staff.getUsername(),
                                PASSWORD,
                                Role.STAFF
                        ))
        )
        .andExpect(status().isConflict())
        .andExpect(jsonPath("$.message")
                .value("Username already exists"));

        assertEquals(usersBefore, userRepository.count());
        }

        @Test
        void shouldRejectCreatingAnotherOwnerThroughApi()
                throws Exception {

        String username = uniqueUsername("new_owner");

        long usersBefore = userRepository.count();

        mockMvc.perform(
                post("/api/users")
                        .session(ownerSession)
                        .with(realCsrf(ownerSession))
                        .contentType("application/json")
                        .content(createUserBody(
                                "Another Owner",
                                username,
                                PASSWORD,
                                Role.OWNER
                        ))
        )
        .andExpect(status().isForbidden())
        .andExpect(jsonPath("$.message")
                .value("Creating another OWNER account is not allowed"));

        assertEquals(usersBefore, userRepository.count());
        assertTrue(userRepository.findByUsername(username).isEmpty());
        }

        @Test
        void shouldRejectOwnerDemotionThroughApi()
                throws Exception {

        mockMvc.perform(
                put("/api/users/{id}", owner.getId())
                        .session(ownerSession)
                        .with(realCsrf(ownerSession))
                        .contentType("application/json")
                        .content("""
                                {
                                        "fullName": "Demoted Owner",
                                        "role": "MANAGER"
                                }
                                """)
        )
        .andExpect(status().isForbidden())
        .andExpect(jsonPath("$.message")
                .value("OWNER account cannot be demoted"));

        User unchangedOwner = userRepository
                .findById(owner.getId())
                .orElseThrow();

        assertEquals(Role.OWNER, unchangedOwner.getRole());
        assertEquals(owner.getFullName(), unchangedOwner.getFullName());
        }

        @Test
        void shouldRejectPromotionToOwnerThroughApi()
                throws Exception {

        mockMvc.perform(
                put("/api/users/{id}", staff.getId())
                        .session(ownerSession)
                        .with(realCsrf(ownerSession))
                        .contentType("application/json")
                        .content("""
                                {
                                        "fullName": "Promoted Staff",
                                        "role": "OWNER"
                                }
                                """)
        )
        .andExpect(status().isForbidden())
        .andExpect(jsonPath("$.message")
                .value("Promoting a user to OWNER is not allowed"));

        User unchangedStaff = userRepository
                .findById(staff.getId())
                .orElseThrow();

        assertEquals(Role.STAFF, unchangedStaff.getRole());
        assertEquals(staff.getFullName(), unchangedStaff.getFullName());
        }

        @Test
        void shouldRejectOwnerDeactivationThroughApi()
                throws Exception {

        mockMvc.perform(
                patch("/api/users/{id}/status", owner.getId())
                        .session(ownerSession)
                        .with(realCsrf(ownerSession))
                        .contentType("application/json")
                        .content("""
                                {"active": false}
                                """)
        )
        .andExpect(status().isForbidden())
        .andExpect(jsonPath("$.message")
                .value("OWNER account cannot be deactivated"));

        User unchangedOwner = userRepository
                .findById(owner.getId())
                .orElseThrow();

        assertTrue(unchangedOwner.isActive());
        }

        static Stream<String> nonexistentUserOperations() {

        return Stream.of(
                "GET",
                "UPDATE",
                "STATUS"
        );
        }

        @ParameterizedTest
        @MethodSource("nonexistentUserOperations")
        void shouldReturnNotFoundForNonexistentUser(
                String operation
        ) throws Exception {

        Long nonexistentId = Long.MAX_VALUE;

        assertFalse(userRepository.existsById(nonexistentId));

        long usersBefore = userRepository.count();

        var request = switch (operation) {

                case "GET" -> get(
                        "/api/users/{id}", nonexistentId
                );

                case "UPDATE" -> put(
                        "/api/users/{id}", nonexistentId
                )
                        .contentType("application/json")
                        .content("""
                                {
                                "fullName": "Missing User",
                                "role": "STAFF"
                                }
                                """);

                case "STATUS" -> patch(
                        "/api/users/{id}/status", nonexistentId
                )
                        .contentType("application/json")
                        .content("""
                                {"active": false}
                                """);

                default -> throw new IllegalArgumentException(
                        "Unknown operation"
                );
        };

        mockMvc.perform(
                request.session(ownerSession)
                        .with(realCsrf(ownerSession))
        )
        .andExpect(status().isNotFound())
        .andExpect(jsonPath("$.message")
                .value("User not found with ID: " + nonexistentId));

        assertEquals(usersBefore, userRepository.count());
        }
}
