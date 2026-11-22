package com.exammanagement.onlineexam.dto.request;

import com.exammanagement.onlineexam.entity.Role;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

@Schema(description = "Optional filters for searching users")
public record UserFilterRequest(

        @Schema(
                description = "Filter by user role",
                example = "STUDENT",
                allowableValues = {"STUDENT", "TEACHER"}
        )
        Role role,

        @Schema(
                description = "Search by first name",
                example = "Ali"
        )
        @Size(
                max = 50,
                message = "First name filter must not exceed 50 characters"
        )
        @Pattern(
                regexp = "^[\\p{L} '-]*$",
                message = "First name filter contains invalid characters"
        )
        String firstName,

        @Schema(
                description = "Search by last name",
                example = "Ahmadi"
        )
        @Size(
                max = 50,
                message = "Last name filter must not exceed 50 characters"
        )
        @Pattern(
                regexp = "^[\\p{L} '-]*$",
                message = "Last name filter contains invalid characters"
        )
        String lastName

) {
}
