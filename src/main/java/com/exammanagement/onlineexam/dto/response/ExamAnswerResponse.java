package com.exammanagement.onlineexam.dto.response;

import com.exammanagement.onlineexam.entity.QuestionType;
import io.swagger.v3.oas.annotations.media.Schema;

import java.time.Instant;

@Schema(description = "Saved student answer")
public record ExamAnswerResponse(

        @Schema(example = "1")
        Long id,

        @Schema(example = "5")
        Long attemptId,

        @Schema(example = "15")
        Long questionId,

        @Schema(example = "MULTIPLE_CHOICE")
        QuestionType questionType,

        @Schema(
                description = "Selected option ID, if applicable"
        )
        Long selectedOptionId,

        @Schema(
                description = "Saved essay text, if applicable"
        )
        String essayAnswer,

        @Schema(
                description = "Last save time determined by the server"
        )
        Instant updatedAt

) {
}
