package com.exammanagement.onlineexam.dto.request;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

import java.time.LocalDate;

@Schema(description = "Request for creating a course")
public record CreateCourseRequest(

        @Schema(example = "Advanced Java")
        @NotBlank(message = "Course title is required")
        @Size(
                min = 3,
                max = 150,
                message = "Course title must be between 3 and 150 characters"
        )
        @Pattern(
                regexp = "^[\\p{L}\\p{N}][\\p{L}\\p{N} .,:()_&+/#-]*$",
                message = "Course title contains invalid characters"
        )
        String title,

        @Schema(example = "2026-12-01") //It is for displaying specifications in Swagger UI.
        @NotNull(message = "Start date is required")
        LocalDate startDate,

        @Schema(example = "2027-03-01")
        @NotNull(message = "End date is required")
        LocalDate endDate

) {
}
