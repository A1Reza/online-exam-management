package com.exammanagement.onlineexam.dto.request;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

@Schema(description = "Option of a multiple-choice question")
public record CreateQuestionOptionRequest(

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
