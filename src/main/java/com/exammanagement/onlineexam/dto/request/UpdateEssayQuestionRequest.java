package com.exammanagement.onlineexam.dto.request;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

@Schema(description = "Request to update an essay question")
public record UpdateEssayQuestionRequest(

        @Schema(
                description = "Updated essay question title",
                example = "Java OOP Principles - Updated"
        )
        @NotBlank(message = "Question title is required")
        @Size(
                min = 3,
                max = 150,
                message = "Question title must be between 3 and 150 characters"
        )
        String title,

        @Schema(
                description = "Updated essay question text",
                example = "Explain the four main OOP principles with examples."
        )
        @NotBlank(message = "Question text is required")
        @Size(
                max = 10000,
                message = "Question text must not exceed 10000 characters"
        )
        String questionText

) {
}
