package com.exammanagement.onlineexam.dto.request;

import com.exammanagement.onlineexam.entity.Role;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

@Schema(description = "Request data for teacher or student registration")
public record RegisterUserRequest(

        @Schema(example = "Ali") //Display descriptions and examples in Swagger
        @NotBlank(message = "First name is required")
        @Size(min = 2, max = 50,
                message = "First name must be between 2 and 50 characters")
        @Pattern(
                regexp = "^[\\p{L}]+(?:[ '-][\\p{L}]+)*$",
                message = "First name contains invalid characters"
        )
        String firstName,

        @Schema(example = "Ahmadi")
        @NotBlank(message = "Last name is required")
        @Size(min = 2, max = 50,
                message = "Last name must be between 2 and 50 characters")
        @Pattern(
                regexp = "^[\\p{L}]+(?:[ '-][\\p{L}]+)*$",
                message = "Last name contains invalid characters"
        )
        String lastName,

        @Schema(example = "ali_ahmadi")
        @NotBlank(message = "Username is required")
        @Size(min = 4, max = 30,
                message = "Username must be between 4 and 30 characters")
        @Pattern(
                regexp = "^[a-z][a-z0-9._-]{3,29}$",
                message = "Username must start with a lowercase letter and contain only lowercase letters, numbers, dots, underscores or hyphens"
        )
        String username,

        @Schema(example = "test12345")
        @NotBlank(message = "Password is required")
        @Size(min = 8, max = 64,
                message = "Password must be between 8 and 64 characters")
        @Pattern(
                regexp = "^\\S+$",
                message = "Password must not contain whitespace"
        )
        String password,

        @Schema(example = "STUDENT",
                allowableValues = {"STUDENT", "TEACHER"})
        @NotNull(message = "Role is required")
        Role role

) {
}
