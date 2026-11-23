package com.exammanagement.onlineexam.dto.request;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

import java.time.LocalDate;

@Schema(description = "Request for updating course information")
public record UpdateCourseRequest(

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

        @Schema(example = "2026-12-01")
        @NotNull(message = "Start date is required")
        LocalDate startDate,

        @Schema(example = "2027-04-01")
        @NotNull(message = "End date is required")
        LocalDate endDate

) {
}
/*
We used `@NotBlank`, `@NotNull`, `@Size`, and `@Pattern` to validate inputs. In the controller,
`@Valid` triggers these checks. According to Spring MVC documentation,
invalid input of this type results in a `MethodArgumentNotValidException`, which is handled by our existing `ApiExceptionHandler`.
*/
