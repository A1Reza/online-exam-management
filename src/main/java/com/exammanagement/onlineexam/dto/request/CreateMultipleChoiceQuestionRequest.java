package com.exammanagement.onlineexam.dto.request;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.util.List;

@Schema(description = "Request to create a multiple-choice question")
public record CreateMultipleChoiceQuestionRequest(

        @Schema(
                description = "Short question title",
                example = "Java Inheritance"
        )
        @NotBlank(message = "Question title is required")
        @Size(
                min = 3,
                max = 150,
                message = "Question title must be between 3 and 150 characters"
        )
        String title,

        @Schema(
                description = "Full question text",
                example = "Which keyword is used for class inheritance in Java?"
        )
        @NotBlank(message = "Question text is required")
        @Size(
                max = 10000,
                message = "Question text must not exceed 10000 characters"
        )
        String questionText,

        @Schema(description = "Question options, minimum two")
        @NotNull(message = "Options are required")
        @Size(
                min = 2,
                message = "A multiple-choice question must have at least two options"
        )
        List<@NotNull @Valid CreateQuestionOptionRequest> options

) {
}
