package com.exammanagement.onlineexam.dto.request;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

@Schema(description = "Request for changing the administrator password")
public record ChangeAdminPasswordRequest(

        @Schema(
                description = "Current password",
                format = "password"
        )
        @NotBlank(message = "Current password is required")
        String currentPassword,

        @Schema(
                description = "New password",
                format = "password"
        )
        @NotBlank(message = "New password is required")
        @Size(
                min = 8,
                max = 64,
                message = "New password must be between 8 and 64 characters"
        )
        @Pattern(
                regexp = "^\\S+$",
                message = "New password must not contain whitespace"
        )
        String newPassword

) {
}
