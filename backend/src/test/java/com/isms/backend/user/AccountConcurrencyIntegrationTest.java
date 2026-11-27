
package com.isms.backend.user;

import com.isms.backend.user.dto.CreateUserRequest;
import com.isms.backend.user.dto.UpdateUserRequest;
import com.isms.backend.user.dto.UpdateUserStatusRequest;
import com.isms.backend.user.exception.DuplicateUsernameException;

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

import java.util.UUID;
import java.util.Set;

import java.util.concurrent.Callable;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.TimeoutException;

import static org.junit.jupiter.api.Assertions.*;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
class AccountConcurrencyIntegrationTest {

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

    private ExecutorService executor;

    private static final String PASSWORD =
            "ConcurrencyPassword123!";

    private static final String NEW_PASSWORD =
            "ConcurrencyUpdated456!";

    private static final long TIMEOUT = 30;

    private User staff;

    private final Set<String> testUsernames =
            ConcurrentHashMap.newKeySet();

    private final Set<String> sessionIds =
            ConcurrentHashMap.newKeySet();

    private final Set<MockHttpSession> sessions =
            ConcurrentHashMap.newKeySet();

    @BeforeEach
    void setUp() {

        executor = Executors.newFixedThreadPool(2);

        transactionTemplate =
                new TransactionTemplate(transactionManager);

        String username =
                "concurrent_" + UUID.randomUUID();

        testUsernames.add(username);

        staff = new User(
                "Concurrency Test Staff",
                username,
                passwordEncoder.encode(PASSWORD),
                Role.STAFF
        );

        staff = userRepository.saveAndFlush(staff);
    }

    @AfterEach
    void cleanUp() throws Exception {

        if (executor != null) {

            executor.shutdownNow();

            assertTrue(
                    executor.awaitTermination(
                            TIMEOUT,
                            TimeUnit.SECONDS
                    ),
                    "Worker threads did not terminate"
            );
        }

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

        for (String username : testUsernames) {

            userRepository.findByUsername(username)
                    .ifPresent(userRepository::delete);
        }

        sessions.clear();
        sessionIds.clear();
        testUsernames.clear();
    }

    // Helper: Wait for a synchronization signal
    private void await(CountDownLatch latch) {

        try {

            assertTrue(
                    latch.await(
                            TIMEOUT,
                            TimeUnit.SECONDS
                    ),
                    "Timed out waiting for another thread"
            );

        } catch (InterruptedException exception) {

            Thread.currentThread().interrupt();

            throw new IllegalStateException(
                    "Worker thread interrupted",
                    exception
            );
        }
    }

    // Helper: Retrieve a worker result
    private <T> T result(Future<T> future)
            throws Exception {

        return future.get(
                TIMEOUT,
                TimeUnit.SECONDS
        );
    }

    // Helper: Check that an operation has not completed
    private void assertOperationWaiting(
            Future<?> future) {

        assertThrows(
                TimeoutException.class,
                () -> future.get(
                        500,
                        TimeUnit.MILLISECONDS
                ),
                "Operation completed before lock release"
        );
    }

    // Helper: Retrieve current database state
    private User persistedStaff() {

        return userRepository
                .findById(staff.getId())
                .orElseThrow();
    }

    // Helper: Login with actual CSRF token
    private MvcResult login(String password)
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

        String token = JsonPath.read(
                csrfResult.getResponse()
                        .getContentAsString(),
                "$.token"
        );

        assertNotNull(token);
        assertFalse(token.isBlank());

        MvcResult loginResult = mockMvc.perform(
                        post("/api/auth/login")
                                .cookie(csrfCookie)
                                .header(
                                        "X-XSRF-TOKEN",
                                        token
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
                .andReturn();

        if (loginResult.getRequest()
                .getSession(false)
                instanceof MockHttpSession session) {

            sessions.add(session);
            sessionIds.add(session.getId());
        }

        return loginResult;
    }

    // Helper: Execute checked operations inside transactions
    private <T> T executeChecked(Callable<T> operation) {

        try {

            return operation.call();

        } catch (Exception exception) {

            throw new IllegalStateException(
                    "Concurrent operation failed",
                    exception
            );
        }
    }

    // Helper: Create an account and identify duplicate rejection
    private boolean createAccount(String username) {

        try {

            userService.createUser(
                    new CreateUserRequest(
                            "Concurrent New User",
                            username,
                            PASSWORD,
                            Role.STAFF
                    )
            );

            return true;

        } catch (DuplicateUsernameException exception) {

            return false;
        }
    }

    // CC-01: Concurrent duplicate username creation
    @Test
    void shouldPreventConcurrentDuplicateUsernames()
            throws Exception {

        String username =
                "duplicate_" + UUID.randomUUID();

        testUsernames.add(username);

        CountDownLatch ready = new CountDownLatch(2);

        CountDownLatch start = new CountDownLatch(1);

        Callable<Boolean> createTask = () -> {

            ready.countDown();

            await(start);

            return createAccount(username);
        };

        Future<Boolean> first =
                executor.submit(createTask);

        Future<Boolean> second =
                executor.submit(createTask);

        try {

            await(ready);

        } finally {

            start.countDown();
        }

        boolean firstCreated = result(first);

        boolean secondCreated = result(second);

        assertNotEquals(
                firstCreated,
                secondCreated,
                "Exactly one creation must succeed"
        );

        long matchingUsers = userRepository.findAll()
                .stream()
                .filter(user ->
                        username.equals(user.getUsername())
                )
                .count();

        assertEquals(1L, matchingUsers);
    }

    // CC-02: Concurrent role and status updates
    @Test
    void shouldPreserveConcurrentRoleAndStatusUpdates()
            throws Exception {

        CountDownLatch roleUpdated =
                new CountDownLatch(1);

        CountDownLatch releaseTransaction =
                new CountDownLatch(1);

        CountDownLatch statusStarted =
                new CountDownLatch(1);

        Future<?> roleUpdate = executor.submit(() ->

                transactionTemplate.executeWithoutResult(status -> {

                    userService.updateUser(
                            staff.getId(),
                            new UpdateUserRequest(
                                    "Updated Concurrent Staff",
                                    Role.MANAGER,
                                    null
                            )
                    );

                    userRepository.flush();

                    roleUpdated.countDown();

                    await(releaseTransaction);
                })
        );

        Future<?> statusUpdate;

        try {

            await(roleUpdated);

            statusUpdate = executor.submit(() -> {

                statusStarted.countDown();

                userService.updateUserStatus(
                        staff.getId(),
                        new UpdateUserStatusRequest(false)
                );
            });

            await(statusStarted);

            assertOperationWaiting(statusUpdate);

        } finally {

            releaseTransaction.countDown();
        }

        result(roleUpdate);
        result(statusUpdate);

        User updated = persistedStaff();

        assertEquals(
                Role.MANAGER,
                updated.getRole()
        );

        assertEquals(
                "Updated Concurrent Staff",
                updated.getFullName()
        );

        assertFalse(updated.isActive());
    }

    // CC-03: Login while password change is uncommitted
    @Test
    void shouldRejectOldPasswordAfterConcurrentPasswordChange()
            throws Exception {

        CountDownLatch passwordUpdated =
                new CountDownLatch(1);

        CountDownLatch releaseTransaction =
                new CountDownLatch(1);

        CountDownLatch loginStarted =
                new CountDownLatch(1);

        Future<?> passwordUpdate = executor.submit(() ->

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

                    passwordUpdated.countDown();

                    await(releaseTransaction);
                })
        );

        Future<MvcResult> loginAttempt;

        try {

            await(passwordUpdated);

            loginAttempt = executor.submit(() -> {

                loginStarted.countDown();

                return login(PASSWORD);
            });

            await(loginStarted);

            assertOperationWaiting(loginAttempt);

        } finally {

            releaseTransaction.countDown();
        }

        result(passwordUpdate);

        MvcResult rejectedLogin =
                result(loginAttempt);

        assertEquals(
                403,
                rejectedLogin.getResponse().getStatus()
        );

        assertTrue(
                passwordEncoder.matches(
                        NEW_PASSWORD,
                        persistedStaff().getPasswordHash()
                )
        );

        MvcResult successfulLogin =
                login(NEW_PASSWORD);

        assertEquals(
                200,
                successfulLogin.getResponse().getStatus()
        );
    }

    // CC-04: Login while deactivation is uncommitted
    @Test
    void shouldRejectLoginAfterConcurrentDeactivation()
            throws Exception {

        CountDownLatch accountDeactivated =
                new CountDownLatch(1);

        CountDownLatch releaseTransaction =
                new CountDownLatch(1);

        CountDownLatch loginStarted =
                new CountDownLatch(1);

        Future<?> deactivation = executor.submit(() ->

                transactionTemplate.executeWithoutResult(status -> {

                    userService.updateUserStatus(
                            staff.getId(),
                            new UpdateUserStatusRequest(false)
                    );

                    userRepository.flush();

                    accountDeactivated.countDown();

                    await(releaseTransaction);
                })
        );

        Future<MvcResult> loginAttempt;

        try {

            await(accountDeactivated);

            loginAttempt = executor.submit(() -> {

                loginStarted.countDown();

                return login(PASSWORD);
            });

            await(loginStarted);

            assertOperationWaiting(loginAttempt);

        } finally {

            releaseTransaction.countDown();
        }

        result(deactivation);

        MvcResult rejectedLogin =
                result(loginAttempt);

        assertEquals(
                403,
                rejectedLogin.getResponse().getStatus()
        );

        assertFalse(persistedStaff().isActive());
    }

    // CC-05: Deactivation overlaps a successful login
    @Test
    void shouldRevokeSessionCreatedBeforeConcurrentDeactivation()
            throws Exception {

        CountDownLatch sessionCreated =
                new CountDownLatch(1);

        CountDownLatch releaseLoginTransaction =
                new CountDownLatch(1);

        CountDownLatch updateStarted =
                new CountDownLatch(1);

        Future<MockHttpSession> loginFuture =
                executor.submit(() ->

                        transactionTemplate.execute(status -> {

                            MvcResult loginResult =
                                    executeChecked(
                                            () -> login(PASSWORD)
                                    );

                            assertEquals(
                                    200,
                                    loginResult.getResponse()
                                            .getStatus()
                            );

                            MockHttpSession session =
                                    (MockHttpSession) loginResult
                                            .getRequest()
                                            .getSession(false);

                            assertNotNull(session);

                            SessionInformation information =
                                    sessionRegistry
                                            .getSessionInformation(
                                                    session.getId()
                                            );

                            assertNotNull(information);

                            assertFalse(
                                    information.isExpired()
                            );

                            sessionCreated.countDown();

                            await(releaseLoginTransaction);

                            return session;
                        })
                );

        Future<?> deactivation;

        try {

            await(sessionCreated);

            deactivation = executor.submit(() -> {

                updateStarted.countDown();

                userService.updateUserStatus(
                        staff.getId(),
                        new UpdateUserStatusRequest(false)
                );
            });

            await(updateStarted);

            assertOperationWaiting(deactivation);

        } finally {

            releaseLoginTransaction.countDown();
        }

        MockHttpSession session = result(loginFuture);

        result(deactivation);

        assertFalse(persistedStaff().isActive());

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
}
