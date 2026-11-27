
package com.isms.backend.user;

import com.isms.backend.user.dto.UpdateUserStatusRequest;
import com.isms.backend.user.dto.UpdateUserRequest;
import com.isms.backend.user.exception.UserNotFoundException;

import org.springframework.data.domain.Sort;

import java.util.List;
import java.util.Optional;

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
import static org.mockito.ArgumentMatchers.any;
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

    private User createExistingUser(
        Long id,
        String username,
        Role role) {

    User user = new User(
            "Test User",
            username,
            PASSWORD_HASH,
            role
    );

    ReflectionTestUtils.setField(user, "id", id);

        user.onCreate();

        return user;
    }

    private User mockExistingUserForUpdate(Role role) {

        User user = createExistingUser(
                1L,
                USERNAME,
                role
        );

        when(userRepository.findByIdForUpdate(1L))
                .thenReturn(Optional.of(user));

        return user;
    }

    private void mockSuccessfulUpdate() {

        when(userRepository.save(any(User.class)))
                .thenAnswer(invocation ->
                        invocation.getArgument(0)
                );
    }


    // UT-13: Retrieve all users
    @Test
    void shouldRetrieveAllUsers() {

        User staff = createExistingUser(
                1L,
                "test_staff",
                Role.STAFF
        );

        User manager = createExistingUser(
                2L,
                "test_manager",
                Role.MANAGER
        );

        Sort expectedSort =
                Sort.by(Sort.Direction.ASC, "id");

        when(userRepository.findAll(expectedSort))
                .thenReturn(List.of(staff, manager));

        List<UserResponse> responses =
                userService.getAllUsers();

        assertEquals(2, responses.size());

        assertEquals(1L, responses.get(0).id());
        assertEquals("test_staff", responses.get(0).username());
        assertEquals(Role.STAFF, responses.get(0).role());

        assertEquals(2L, responses.get(1).id());
        assertEquals("test_manager", responses.get(1).username());
        assertEquals(Role.MANAGER, responses.get(1).role());

        verify(userRepository).findAll(expectedSort);

        verifyNoInteractions(
                passwordEncoder,
                sessionRevocationService
        );
    }

    // UT-14: Retrieve an empty user list
    @Test
    void shouldReturnEmptyUserList() {

        Sort expectedSort =
                Sort.by(Sort.Direction.ASC, "id");

        when(userRepository.findAll(expectedSort))
                .thenReturn(List.of());

        List<UserResponse> responses =
                userService.getAllUsers();

        assertNotNull(responses);

        assertTrue(responses.isEmpty());

        verify(userRepository).findAll(expectedSort);

        verifyNoInteractions(
                passwordEncoder,
                sessionRevocationService
        );
    }

    // UT-15: Retrieve a specific user
    @Test
    void shouldRetrieveUserById() {

        User user = createExistingUser(
                1L,
                USERNAME,
                Role.STAFF
        );

        when(userRepository.findById(1L))
                .thenReturn(Optional.of(user));

        UserResponse response =
                userService.getUserById(1L);

        assertEquals(1L, response.id());

        assertEquals("Test User", response.fullName());

        assertEquals(USERNAME, response.username());

        assertEquals(Role.STAFF, response.role());

        assertTrue(response.active());

        assertEquals(
                user.getCreatedAt(),
                response.createdAt()
        );

        verify(userRepository).findById(1L);

        verifyNoInteractions(
                passwordEncoder,
                sessionRevocationService
        );
    }

    // UT-16: Retrieve a nonexistent user
    @Test
    void shouldRejectRetrievalOfNonexistentUser() {

        when(userRepository.findById(999L))
                .thenReturn(Optional.empty());

        UserNotFoundException exception =
                assertThrows(
                        UserNotFoundException.class,
                        () -> userService.getUserById(999L)
                );

        assertEquals(
                "User not found with ID: 999",
                exception.getMessage()
        );

        verify(userRepository).findById(999L);

        verifyNoInteractions(
                passwordEncoder,
                sessionRevocationService
        );
    }

    // UT-17: Update full name without revoking sessions
    @Test
    void shouldUpdateFullNameWithoutRevokingSessions() {

        User user =
                mockExistingUserForUpdate(Role.STAFF);

        mockSuccessfulUpdate();

        UserResponse response = userService.updateUser(
                1L,
                new UpdateUserRequest(
                        "  Updated Staff Name  ",
                        Role.STAFF,
                        null
                )
        );

        assertEquals(
                "Updated Staff Name",
                response.fullName()
        );

        assertEquals(
                "Updated Staff Name",
                user.getFullName()
        );

        assertEquals(Role.STAFF, response.role());

        assertEquals(USERNAME, response.username());

        assertEquals(
                PASSWORD_HASH,
                user.getPasswordHash()
        );

        assertTrue(response.active());

        verify(userRepository).findByIdForUpdate(1L);

        verify(userRepository).save(user);

        verifyNoInteractions(
                passwordEncoder,
                sessionRevocationService
        );
    }

    // UT-18: Update role and request session revocation
    @Test
    void shouldUpdateRoleAndRequestSessionRevocation() {

        User user =
                mockExistingUserForUpdate(Role.STAFF);

        mockSuccessfulUpdate();

        UserResponse response = userService.updateUser(
                1L,
                new UpdateUserRequest(
                        "Test User",
                        Role.MANAGER,
                        null
                )
        );

        assertEquals(Role.MANAGER, response.role());

        assertEquals(Role.MANAGER, user.getRole());

        assertEquals(
                PASSWORD_HASH,
                user.getPasswordHash()
        );

        verify(userRepository).findByIdForUpdate(1L);

        verify(userRepository).save(user);

        verify(sessionRevocationService)
                .revokeSessionsAfterCommit(USERNAME);

        verifyNoInteractions(passwordEncoder);
    }

    // UT-19: Update password and request session revocation
    @Test
    void shouldUpdatePasswordAndRequestSessionRevocation() {

        User user =
                mockExistingUserForUpdate(Role.STAFF);

        String newPassword = "UpdatedPassword456!";

        String newPasswordHash = "updated-mocked-hash";

        when(passwordEncoder.encode(newPassword))
                .thenReturn(newPasswordHash);

        mockSuccessfulUpdate();

        UserResponse response = userService.updateUser(
                1L,
                new UpdateUserRequest(
                        "Test User",
                        Role.STAFF,
                        newPassword
                )
        );

        assertNotNull(response);

        assertEquals(Role.STAFF, response.role());

        assertEquals(
                newPasswordHash,
                user.getPasswordHash()
        );

        assertNotEquals(
                newPassword,
                user.getPasswordHash()
        );

        assertNotEquals(
                PASSWORD_HASH,
                user.getPasswordHash()
        );

        verify(passwordEncoder).encode(newPassword);

        verify(userRepository).findByIdForUpdate(1L);

        verify(userRepository).save(user);

        verify(sessionRevocationService)
                .revokeSessionsAfterCommit(USERNAME);
    }

    // UT-20: Reject OWNER demotion
    @Test
    void shouldRejectOwnerDemotion() {

        User owner =
                mockExistingUserForUpdate(Role.OWNER);

        InvalidUserOperationException exception =
                assertThrows(
                        InvalidUserOperationException.class,
                        () -> userService.updateUser(
                                1L,
                                new UpdateUserRequest(
                                        "Test User",
                                        Role.MANAGER,
                                        null
                                )
                        )
                );

        assertEquals(
                "OWNER account cannot be demoted",
                exception.getMessage()
        );

        assertEquals(Role.OWNER, owner.getRole());

        verify(userRepository).findByIdForUpdate(1L);

        verify(userRepository, never())
                .save(any(User.class));

        verifyNoInteractions(
                passwordEncoder,
                sessionRevocationService
        );
    }

    // UT-21: Reject promotion to OWNER
    @Test
    void shouldRejectPromotionToOwner() {

        User staff =
                mockExistingUserForUpdate(Role.STAFF);

        InvalidUserOperationException exception =
                assertThrows(
                        InvalidUserOperationException.class,
                        () -> userService.updateUser(
                                1L,
                                new UpdateUserRequest(
                                        "Test User",
                                        Role.OWNER,
                                        null
                                )
                        )
                );

        assertEquals(
                "Promoting a user to OWNER is not allowed",
                exception.getMessage()
        );

        assertEquals(Role.STAFF, staff.getRole());

        verify(userRepository).findByIdForUpdate(1L);

        verify(userRepository, never())
                .save(any(User.class));

        verifyNoInteractions(
                passwordEncoder,
                sessionRevocationService
        );
    }

    // UT-22: Reject update of a nonexistent user
    @Test
    void shouldRejectUpdateOfNonexistentUser() {

        when(userRepository.findByIdForUpdate(999L))
                .thenReturn(Optional.empty());

        UserNotFoundException exception =
                assertThrows(
                        UserNotFoundException.class,
                        () -> userService.updateUser(
                                999L,
                                new UpdateUserRequest(
                                        "Updated User",
                                        Role.STAFF,
                                        null
                                )
                        )
                );

        assertEquals(
                "User not found with ID: 999",
                exception.getMessage()
        );

        verify(userRepository).findByIdForUpdate(999L);

        verify(userRepository, never())
                .save(any(User.class));

        verifyNoInteractions(
                passwordEncoder,
                sessionRevocationService
        );
    }

    // UT-28: Reject invalid password during update
    @Test
    void shouldRejectInvalidPasswordDuringUpdate() {

        User user =
                mockExistingUserForUpdate(Role.STAFF);

        InvalidUserInputException exception =
                assertThrows(
                        InvalidUserInputException.class,
                        () -> userService.updateUser(
                                1L,
                                new UpdateUserRequest(
                                        "Updated User",
                                        Role.MANAGER,
                                        "short"
                                )
                        )
                );

        assertEquals(
                "Password must contain at least 12 characters",
                exception.getMessage()
        );

        // Verify the original account remains unchanged
        assertEquals("Test User", user.getFullName());

        assertEquals(Role.STAFF, user.getRole());

        assertEquals(
                PASSWORD_HASH,
                user.getPasswordHash()
        );

        assertTrue(user.isActive());

        verify(userRepository).findByIdForUpdate(1L);

        verify(userRepository, never())
                .save(any(User.class));

        verifyNoInteractions(
                passwordEncoder,
                sessionRevocationService
        );
    }


    // UT-23: Deactivate an active account
    @Test
    void shouldDeactivateActiveAccount() {

        User user =
                mockExistingUserForUpdate(Role.STAFF);

        assertTrue(user.isActive());

        mockSuccessfulUpdate();

        UserResponse response =
                userService.updateUserStatus(
                        1L,
                        new UpdateUserStatusRequest(false)
                );

        assertFalse(response.active());

        assertFalse(user.isActive());

        assertEquals(Role.STAFF, response.role());

        assertEquals(USERNAME, response.username());

        assertEquals(
                PASSWORD_HASH,
                user.getPasswordHash()
        );

        verify(userRepository)
                .findByIdForUpdate(1L);

        verify(userRepository)
                .save(user);

        verify(sessionRevocationService)
                .revokeSessionsAfterCommit(USERNAME);

        verifyNoInteractions(passwordEncoder);
    }

    // UT-24: Reactivate an inactive account
    @Test
    void shouldReactivateInactiveAccount() {

        User user =
                mockExistingUserForUpdate(Role.STAFF);

        user.setActive(false);

        assertFalse(user.isActive());

        mockSuccessfulUpdate();

        UserResponse response =
                userService.updateUserStatus(
                        1L,
                        new UpdateUserStatusRequest(true)
                );

        assertTrue(response.active());

        assertTrue(user.isActive());

        assertEquals(Role.STAFF, response.role());

        assertEquals(USERNAME, response.username());

        assertEquals(
                PASSWORD_HASH,
                user.getPasswordHash()
        );

        verify(userRepository)
                .findByIdForUpdate(1L);

        verify(userRepository)
                .save(user);

        verify(sessionRevocationService)
                .revokeSessionsAfterCommit(USERNAME);

        verifyNoInteractions(passwordEncoder);
    }

    // UT-25: Reject OWNER deactivation
    @Test
    void shouldRejectOwnerDeactivation() {

        User owner =
                mockExistingUserForUpdate(Role.OWNER);

        InvalidUserOperationException exception =
                assertThrows(
                        InvalidUserOperationException.class,
                        () -> userService.updateUserStatus(
                                1L,
                                new UpdateUserStatusRequest(false)
                        )
                );

        assertEquals(
                "OWNER account cannot be deactivated",
                exception.getMessage()
        );

        assertTrue(owner.isActive());

        assertEquals(Role.OWNER, owner.getRole());

        verify(userRepository)
                .findByIdForUpdate(1L);

        verify(userRepository, never())
                .save(any(User.class));

        verifyNoInteractions(
                passwordEncoder,
                sessionRevocationService
        );
    }

    // UT-26: Preserve sessions when status is unchanged
    @Test
    void shouldPreserveSessionsWhenStatusIsUnchanged() {

        User user =
                mockExistingUserForUpdate(Role.STAFF);

        mockSuccessfulUpdate();

        UserResponse response =
                userService.updateUserStatus(
                        1L,
                        new UpdateUserStatusRequest(true)
                );

        assertTrue(response.active());

        assertTrue(user.isActive());

        assertEquals(Role.STAFF, response.role());

        assertEquals(
                PASSWORD_HASH,
                user.getPasswordHash()
        );

        verify(userRepository)
                .findByIdForUpdate(1L);

        verify(userRepository)
                .save(user);

        verifyNoInteractions(
                passwordEncoder,
                sessionRevocationService
        );
    }

    // UT-27: Reject status update of nonexistent user
    @Test
    void shouldRejectStatusUpdateOfNonexistentUser() {

        when(userRepository.findByIdForUpdate(999L))
                .thenReturn(Optional.empty());

        UserNotFoundException exception =
                assertThrows(
                        UserNotFoundException.class,
                        () -> userService.updateUserStatus(
                                999L,
                                new UpdateUserStatusRequest(false)
                        )
                );

        assertEquals(
                "User not found with ID: 999",
                exception.getMessage()
        );

        verify(userRepository)
                .findByIdForUpdate(999L);

        verify(userRepository, never())
                .save(any(User.class));

        verifyNoInteractions(
                passwordEncoder,
                sessionRevocationService
        );
    }


}
