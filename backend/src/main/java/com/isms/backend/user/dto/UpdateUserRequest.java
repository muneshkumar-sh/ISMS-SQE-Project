package com.isms.backend.user.dto;

import com.isms.backend.user.Role;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record UpdateUserRequest(

        @NotBlank(message = "Full name is required")
        @Size(max = 100, message = "Full name must not exceed 100 characters")
        String fullName,

        @NotNull(message = "Role is required")
        Role role,

        @Size(min = 12, max = 72,
                message = "Password must contain between 12 and 72 characters")
        String password

) {
}