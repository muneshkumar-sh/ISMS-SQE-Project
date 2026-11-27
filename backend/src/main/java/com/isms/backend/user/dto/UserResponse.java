package com.isms.backend.user.dto;

import com.isms.backend.user.Role;
import com.isms.backend.user.User;

import java.time.LocalDateTime;

public record UserResponse(

        Long id,
        String fullName,
        String username,
        Role role,
        boolean active,
        LocalDateTime createdAt

) {

    public static UserResponse from(User user) {

        return new UserResponse(
                user.getId(),
                user.getFullName(),
                user.getUsername(),
                user.getRole(),
                user.isActive(),
                user.getCreatedAt()
        );
    }
}