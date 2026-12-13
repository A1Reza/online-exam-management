package com.exammanagement.onlineexam.dto.response;

import com.exammanagement.onlineexam.entity.ExamAttemptStatus;
import io.swagger.v3.oas.annotations.media.Schema;

import java.time.Instant;

@Schema(description = "Exam attempt status and remaining time")
public record ExamAttemptStatusResponse(

        Long attemptId,

        Long examId,

        Long courseId,

        ExamAttemptStatus status,

        Instant startedAt,

        Instant expiresAt,

        Instant serverTime,

        @Schema(example = "2700")
        long remainingSeconds

) {
}
