package com.exammanagement.onlineexam.dto.request;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

@Schema(description = "Request to create an essay question")
public record CreateEssayQuestionRequest(

        @Schema(
                description = "Short question title",
                example = "Java OOP Principles"
        )
        @NotBlank(message = "Question title is required")
        @Size(
                min = 3,
                max = 150,
                message = "Question title must be between 3 and 150 characters"
        )
        String title,

        @Schema(
                description = "Full essay question text",
                example = "Explain the four main principles of object-oriented programming."
        )
        @NotBlank(message = "Question text is required")
        @Size(
                max = 10000,
                message = "Question text must not exceed 10000 characters"
        )
        String questionText

) {
}
