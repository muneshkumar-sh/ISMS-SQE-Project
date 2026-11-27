package com.isms.backend.user;

import com.isms.backend.user.dto.CreateUserRequest;
import com.isms.backend.user.dto.UpdateUserRequest;
import com.isms.backend.user.dto.UpdateUserStatusRequest;
import com.isms.backend.user.dto.UserResponse;
import com.isms.backend.security.SessionRevocationService;
import com.isms.backend.user.exception.DuplicateUsernameException;
import com.isms.backend.user.exception.InvalidUserInputException;
import com.isms.backend.user.exception.InvalidUserOperationException;
import com.isms.backend.user.exception.UserNotFoundException;

import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.data.domain.Sort;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.nio.charset.StandardCharsets;
import java.util.List;

@Service
@Transactional(readOnly = true)
public class UserService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final SessionRevocationService sessionRevocationService;

    public UserService(
            UserRepository userRepository,
            PasswordEncoder passwordEncoder,
            SessionRevocationService sessionRevocationService) {

        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
        this.sessionRevocationService = sessionRevocationService;
    }

    // Create a new user
    @Transactional
    public UserResponse createUser(CreateUserRequest request) {

        if (request.role() == Role.OWNER) {
            throw new InvalidUserOperationException(
                    "Creating another OWNER account is not allowed"
            );
        }

        String username = request.username().strip();
        String fullName = request.fullName().strip();

        if (userRepository.existsByUsername(username)) {
            throw new DuplicateUsernameException();
        }

        validatePassword(request.password());

        String passwordHash =
                passwordEncoder.encode(request.password());

        User user = new User(
                fullName,
                username,
                passwordHash,
                request.role()
        );

        try {
            User savedUser = userRepository.saveAndFlush(user);

            return UserResponse.from(savedUser);

        } catch (DataIntegrityViolationException exception) {

            if (isDuplicateUsername(exception)) {
                throw new DuplicateUsernameException();
            }

            throw exception;
        }
    }

    // Retrieve all users
    public List<UserResponse> getAllUsers() {

        return userRepository
                .findAll(Sort.by(Sort.Direction.ASC, "id"))
                .stream()
                .map(UserResponse::from)
                .toList();
    }

    // Retrieve a specific user
    public UserResponse getUserById(Long id) {

        User user = findUser(id);

        return UserResponse.from(user);
    }

    // Update user information
    @Transactional
    public UserResponse updateUser(
            Long id,
            UpdateUserRequest request) {

        User user = findUserForUpdate(id);

        if (user.getRole() == Role.OWNER
                && request.role() != Role.OWNER) {

            throw new InvalidUserOperationException(
                    "OWNER account cannot be demoted"
            );
        }

        if (user.getRole() != Role.OWNER
                && request.role() == Role.OWNER) {

            throw new InvalidUserOperationException(
                    "Promoting a user to OWNER is not allowed"
            );
        }

        boolean roleChanged =
                user.getRole() != request.role();

        boolean passwordChanged =
                request.password() != null;

        if (passwordChanged) {

            validatePassword(request.password());

            user.setPasswordHash(
                    passwordEncoder.encode(request.password())
            );
        }

        user.setFullName(request.fullName().strip());
        user.setRole(request.role());

        User updatedUser = userRepository.save(user);

        if (roleChanged || passwordChanged) {

            sessionRevocationService.revokeSessionsAfterCommit(
                    updatedUser.getUsername()
            );
        }

        return UserResponse.from(updatedUser);
    }

    // Activate or deactivate a user
    @Transactional
    public UserResponse updateUserStatus(
            Long id,
            UpdateUserStatusRequest request) {

        User user = findUserForUpdate(id);

        if (user.getRole() == Role.OWNER
                && !request.active()) {

            throw new InvalidUserOperationException(
                    "OWNER account cannot be deactivated"
            );
        }

        boolean statusChanged =
                user.isActive() != request.active();

        user.setActive(request.active());

        User updatedUser = userRepository.save(user);

        if (statusChanged) {

            sessionRevocationService.revokeSessionsAfterCommit(
                    updatedUser.getUsername()
            );
        }

        return UserResponse.from(updatedUser);
    }

    // Find user or throw exception
    private User findUser(Long id) {

        return userRepository.findById(id)
                .orElseThrow(
                        () -> new UserNotFoundException(id)
                );
    }

    // Find and lock user for concurrent update protection
    private User findUserForUpdate(Long id) {

        return userRepository.findByIdForUpdate(id)
                .orElseThrow(
                        () -> new UserNotFoundException(id)
                );
    }
    // Validate password before BCrypt encoding
    private void validatePassword(String password) {

        if (password == null
                || password.isBlank()
                || password.length() < 12) {

            throw new InvalidUserInputException(
                    "Password must contain at least 12 characters"
            );
        }

        int passwordBytes = password
                .getBytes(StandardCharsets.UTF_8)
                .length;

        if (passwordBytes > 72) {

            throw new InvalidUserInputException(
                    "Password must not exceed 72 UTF-8 bytes"
            );
        }
    }

    // Identify duplicate username database violations
    private boolean isDuplicateUsername(
            DataIntegrityViolationException exception) {

        Throwable cause = exception;

        while (cause != null) {

            if (cause instanceof java.sql.SQLException sqlException) {

                if (sqlException.getErrorCode() == 1062
                        && sqlException.getMessage() != null
                        && sqlException.getMessage()
                                .contains("uk_users_username")) {

                    return true;
                }
            }

            cause = cause.getCause();
        }

        return false;
    }
}