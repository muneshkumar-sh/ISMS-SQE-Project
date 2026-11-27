
package com.isms.backend.user;

import com.isms.backend.security.SessionRevocationService;

import com.isms.backend.user.dto.CreateUserRequest;
import com.isms.backend.user.dto.UserResponse;

import com.isms.backend.user.exception.DuplicateUsernameException;
import com.isms.backend.user.exception.InvalidUserInputException;
import com.isms.backend.user.exception.InvalidUserOperationException;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import org.mockito.ArgumentCaptor;

import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.util.ReflectionTestUtils;

import java.sql.SQLException;
import java.nio.charset.StandardCharsets;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class UserServiceTest {

    private UserRepository userRepository;

    private PasswordEncoder passwordEncoder;

    private SessionRevocationService sessionRevocationService;

    private UserService userService;

    private static final String PASSWORD =
            "ValidPassword123!";

    private static final String PASSWORD_HASH =
            "mocked-bcrypt-password-hash";

    private static final String USERNAME =
            "test_staff";

    @BeforeEach
    void setUp() {

        userRepository =
                mock(UserRepository.class);

        passwordEncoder =
                mock(PasswordEncoder.class);

        sessionRevocationService =
                mock(SessionRevocationService.class);

        userService = new UserService(
                userRepository,
                passwordEncoder,
                sessionRevocationService
        );
    }

    // Helper: Prepare a successful repository save
    private void mockSuccessfulSave(String password) {

        when(passwordEncoder.encode(password))
                .thenReturn(PASSWORD_HASH);

        when(userRepository.saveAndFlush(any(User.class)))
                .thenAnswer(invocation -> {

                    User user = invocation.getArgument(0);

                    ReflectionTestUtils.setField(
                            user,
                            "id",
                            1L
                    );

                    user.onCreate();

                    return user;
                });
    }

    // Helper: Create a standard request
    private CreateUserRequest createRequest(
            Role role,
            String password) {

        return new CreateUserRequest(
                "Test Staff",
                USERNAME,
                password,
                role
        );
    }

    // Helper: Verify that an invalid password is rejected
    private void assertInvalidPassword(
            String password,
            String expectedMessage) {

        InvalidUserInputException exception =
                assertThrows(
                        InvalidUserInputException.class,
                        () -> userService.createUser(
                                createRequest(
                                        Role.STAFF,
                                        password
                                )
                        )
                );

        assertEquals(
                expectedMessage,
                exception.getMessage()
        );

        verifyNoInteractions(passwordEncoder);

        verify(userRepository, never())
                .saveAndFlush(any(User.class));

        verifyNoInteractions(sessionRevocationService);
    }

    // UT-01: Create a STAFF account
    @Test
    void shouldCreateStaffAccount() {

        mockSuccessfulSave(PASSWORD);

        UserResponse response = userService.createUser(
                createRequest(Role.STAFF, PASSWORD)
        );

        assertNotNull(response);

        assertEquals(1L, response.id());

        assertEquals("Test Staff", response.fullName());

        assertEquals(USERNAME, response.username());

        assertEquals(Role.STAFF, response.role());

        assertTrue(response.active());

        assertNotNull(response.createdAt());

        ArgumentCaptor<User> captor =
                ArgumentCaptor.forClass(User.class);

        verify(userRepository)
                .saveAndFlush(captor.capture());

        User savedUser = captor.getValue();

        assertEquals(
                PASSWORD_HASH,
                savedUser.getPasswordHash()
        );

        assertNotEquals(
                PASSWORD,
                savedUser.getPasswordHash()
        );

        verify(userRepository)
                .existsByUsername(USERNAME);

        verify(passwordEncoder)
                .encode(PASSWORD);

        verifyNoInteractions(sessionRevocationService);
    }

    // UT-02: Create a MANAGER account
    @Test
    void shouldCreateManagerAccount() {

        mockSuccessfulSave(PASSWORD);

        UserResponse response = userService.createUser(
                new CreateUserRequest(
                        "Test Manager",
                        "test_manager",
                        PASSWORD,
                        Role.MANAGER
                )
        );

        assertEquals(
                "Test Manager",
                response.fullName()
        );

        assertEquals(
                "test_manager",
                response.username()
        );

        assertEquals(
                Role.MANAGER,
                response.role()
        );

        assertTrue(response.active());

        verify(userRepository)
                .saveAndFlush(any(User.class));

        verify(passwordEncoder)
                .encode(PASSWORD);

        verifyNoInteractions(sessionRevocationService);
    }

    // UT-03: Reject creation of another OWNER
    @Test
    void shouldRejectOwnerAccountCreation() {

        InvalidUserOperationException exception =
                assertThrows(
                        InvalidUserOperationException.class,
                        () -> userService.createUser(
                                createRequest(
                                        Role.OWNER,
                                        PASSWORD
                                )
                        )
                );

        assertEquals(
                "Creating another OWNER account is not allowed",
                exception.getMessage()
        );

        verifyNoInteractions(
                userRepository,
                passwordEncoder,
                sessionRevocationService
        );
    }

    // UT-04: Reject an existing username
    @Test
    void shouldRejectDuplicateUsername() {

        when(userRepository.existsByUsername(USERNAME))
                .thenReturn(true);

        DuplicateUsernameException exception =
                assertThrows(
                        DuplicateUsernameException.class,
                        () -> userService.createUser(
                                createRequest(
                                        Role.STAFF,
                                        PASSWORD
                                )
                        )
                );

        assertEquals(
                "Username already exists",
                exception.getMessage()
        );

        verify(userRepository)
                .existsByUsername(USERNAME);

        verify(userRepository, never())
                .saveAndFlush(any(User.class));

        verifyNoInteractions(
                passwordEncoder,
                sessionRevocationService
        );
    }

    // UT-05: Handle database duplicate constraint violation
    @Test
    void shouldHandleDatabaseDuplicateUsernameViolation() {

        when(passwordEncoder.encode(PASSWORD))
                .thenReturn(PASSWORD_HASH);

        SQLException sqlException =
                new SQLException(
                        "Duplicate entry for key 'users.uk_users_username'",
                        "23000",
                        1062
                );

        DataIntegrityViolationException databaseException =
                new DataIntegrityViolationException(
                        "Database constraint violation",
                        sqlException
                );

        when(userRepository.saveAndFlush(any(User.class)))
                .thenThrow(databaseException);

        DuplicateUsernameException exception =
                assertThrows(
                        DuplicateUsernameException.class,
                        () -> userService.createUser(
                                createRequest(
                                        Role.STAFF,
                                        PASSWORD
                                )
                        )
                );

        assertEquals(
                "Username already exists",
                exception.getMessage()
        );

        verify(userRepository)
                .saveAndFlush(any(User.class));

        verifyNoInteractions(sessionRevocationService);
    }

    // UT-06: Propagate unrelated database errors
    @Test
    void shouldPropagateUnrelatedDatabaseErrors() {

        when(passwordEncoder.encode(PASSWORD))
                .thenReturn(PASSWORD_HASH);

        SQLException sqlException =
                new SQLException(
                        "Column cannot be null",
                        "23000",
                        1048
                );

        DataIntegrityViolationException databaseException =
                new DataIntegrityViolationException(
                        "Unrelated database error",
                        sqlException
                );

        when(userRepository.saveAndFlush(any(User.class)))
                .thenThrow(databaseException);

        DataIntegrityViolationException exception =
                assertThrows(
                        DataIntegrityViolationException.class,
                        () -> userService.createUser(
                                createRequest(
                                        Role.STAFF,
                                        PASSWORD
                                )
                        )
                );

        assertSame(databaseException, exception);

        verify(userRepository)
                .saveAndFlush(any(User.class));

        verifyNoInteractions(sessionRevocationService);
    }

    // UT-07: Reject a password below 12 characters
    @Test
    void shouldRejectShortPassword() {

        String shortPassword = "a".repeat(11);

        assertInvalidPassword(
                shortPassword,
                "Password must contain at least 12 characters"
        );
    }

    // UT-08: Reject a blank password
    @Test
    void shouldRejectBlankPassword() {

        String blankPassword = " ".repeat(12);

        assertInvalidPassword(
                blankPassword,
                "Password must contain at least 12 characters"
        );
    }

    // UT-09: Reject a null password
    @Test
    void shouldRejectNullPassword() {

        assertInvalidPassword(
                null,
                "Password must contain at least 12 characters"
        );
    }

    // UT-10: Reject a password exceeding 72 UTF-8 bytes
    @Test
    void shouldRejectPasswordExceeding72Bytes() {

        String oversizedPassword =
                "\u00E9".repeat(36) + "a";

        assertEquals(
                73,
                oversizedPassword
                        .getBytes(StandardCharsets.UTF_8)
                        .length
        );

        assertInvalidPassword(
                oversizedPassword,
                "Password must not exceed 72 UTF-8 bytes"
        );
    }

    // UT-11: Accept a password exactly 72 UTF-8 bytes
    @Test
    void shouldAcceptPasswordOfExactly72Bytes() {

        String boundaryPassword =
                "\u00E9".repeat(36);

        assertEquals(
                72,
                boundaryPassword
                        .getBytes(StandardCharsets.UTF_8)
                        .length
        );

        mockSuccessfulSave(boundaryPassword);

        UserResponse response = userService.createUser(
                createRequest(
                        Role.STAFF,
                        boundaryPassword
                )
        );

        assertNotNull(response);

        assertEquals(Role.STAFF, response.role());

        verify(passwordEncoder)
                .encode(boundaryPassword);

        verify(userRepository)
                .saveAndFlush(any(User.class));

        verifyNoInteractions(sessionRevocationService);
    }

    // UT-12: Trim username and full name
    @Test
    void shouldTrimUsernameAndFullName() {

        mockSuccessfulSave(PASSWORD);

        UserResponse response = userService.createUser(
                new CreateUserRequest(
                        "  Test Staff  ",
                        "  test_staff  ",
                        PASSWORD,
                        Role.STAFF
                )
        );

        assertEquals(
                "Test Staff",
                response.fullName()
        );

        assertEquals(
                "test_staff",
                response.username()
        );

        ArgumentCaptor<User> captor =
                ArgumentCaptor.forClass(User.class);

        verify(userRepository)
                .saveAndFlush(captor.capture());

        User savedUser = captor.getValue();

        assertEquals(
                "Test Staff",
                savedUser.getFullName()
        );

        assertEquals(
                "test_staff",
                savedUser.getUsername()
        );

        verify(userRepository)
                .existsByUsername("test_staff");

        verify(passwordEncoder)
                .encode(PASSWORD);

        verifyNoInteractions(sessionRevocationService);
    }
}
