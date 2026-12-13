package com.exammanagement.onlineexam.dto.request;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

@Schema(description = "Save or update a student's answer")
public record SaveExamAnswerRequest(

        @Schema(
                description = "Selected option ID for a multiple-choice question; null for an essay question",
                example = "41",
                nullable = true
        )
        @Positive(message = "Selected option ID must be positive")
        Long selectedOptionId,

        @Schema(
                description = "Answer text for an essay question; null for a multiple-choice question",
                example = "Encapsulation protects internal object state.",
                nullable = true
        )
        @Size(
                max = 10000,
                message = "Essay answer must not exceed 10000 characters"
        )
        String essayAnswer

) {
}
