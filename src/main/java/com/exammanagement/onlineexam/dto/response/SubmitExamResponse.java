package com.exammanagement.onlineexam.dto.response;

import com.exammanagement.onlineexam.entity.ExamAttemptStatus;
import io.swagger.v3.oas.annotations.media.Schema;

import java.time.Instant;

@Schema(description = "Final exam submission result")
public record SubmitExamResponse(

        @Schema(example = "5")
        Long attemptId,

        @Schema(example = "10")
        Long examId,

        @Schema(example = "3")
        Long courseId,

        @Schema(example = "SUBMITTED")
        ExamAttemptStatus status,

        @Schema(
                description = "Server-side submission time in UTC"
        )
        Instant submittedAt

) {
}
