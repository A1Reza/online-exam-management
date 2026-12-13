package com.exammanagement.onlineexam.dto.response;

import com.exammanagement.onlineexam.entity.ExamAttemptStatus;
import io.swagger.v3.oas.annotations.media.Schema;

import java.time.Instant;

@Schema(description = "Student exam attempt information")
public record ExamAttemptResponse(

        @Schema(example = "1")
        Long id,

        @Schema(example = "10")
        Long examId,

        @Schema(example = "5")
        Long courseId,

        @Schema(example = "IN_PROGRESS")
        ExamAttemptStatus status,

        @Schema(
                description = "Server-side start time in UTC",
                example = "2026-12-13T10:00:00Z"
        )
        Instant startedAt,

        @Schema(
                description = "Server-side attempt expiration time in UTC",
                example = "2026-12-13T11:00:00Z"
        )
        Instant expiresAt

) {
}
