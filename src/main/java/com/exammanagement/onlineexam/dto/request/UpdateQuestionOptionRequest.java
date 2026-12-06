package com.exammanagement.onlineexam.dto.request;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

@Schema(description = "Option supplied when updating a multiple-choice question")
public record UpdateQuestionOptionRequest(

        @Schema(
                description = "Existing option ID; omit for a new option",
                example = "11",
                nullable = true
        )
        @Positive(message = "Option ID must be positive")
        Long id,

        @Schema(
                description = "Option text",
                example = "extends"
        )
        @NotBlank(message = "Option text is required")
        @Size(
                max = 5000,
                message = "Option text must not exceed 5000 characters"
        )
        String optionText,

        @Schema(
                description = "Whether this option is correct",
                example = "true"
        )
        @NotNull(message = "Correct flag is required")
        Boolean correct

) {
}
