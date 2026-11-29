package com.exammanagement.onlineexam.dto.request;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

@Schema(description = "Request for creating an exam")
public record CreateExamRequest(

        @Schema(
                description = "Exam title",
                example = "Java Midterm Exam"
        )
        @NotBlank(message = "Exam title is required")
        @Size(
                min = 3,
                max = 150,
                message = "Exam title must be between 3 and 150 characters"
        )
        String title,

        @Schema(
                description = "Exam description",
                example = "Midterm examination covering Java fundamentals"
        )
        @NotBlank(message = "Exam description is required")
        @Size(
                max = 5000,
                message = "Exam description must not exceed 5000 characters"
        )
        String description,

        @Schema(
                description = "Exam duration in minutes",
                example = "60"
        )
        @NotNull(message = "Exam duration is required")
        @Positive(message = "Exam duration must be greater than zero")
        Integer durationMinutes

) {
}
