package com.exammanagement.onlineexam.dto.request;

import com.exammanagement.onlineexam.entity.Role;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

@Schema(description = "Optional filters for searching users")
public record UserFilterRequest(

        @Schema(
                description = "Filter by user role",
                example = "TEACHER"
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
                regexp = "^[A-Za-z\\u0621-\\u063A\\u0641-\\u064A\\u067E\\u0686\\u0698\\u06A9\\u06AF\\u06CC '-]*$",
                message = "First name filter contains invalid characters"
        )
        String firstName,

        @Schema(
                description = "Search by last name",
                example = "Noori"
        )
        @Size(
                max = 50,
                message = "Last name filter must not exceed 50 characters"
        )
        @Pattern(
                regexp = "^[A-Za-z\\u0621-\\u063A\\u0641-\\u064A\\u067E\\u0686\\u0698\\u06A9\\u06AF\\u06CC '-]*$",
                message = "Last name filter contains invalid characters"
        )
        String lastName

) {
}
