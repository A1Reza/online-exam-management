package com.exammanagement.onlineexam.dto.response;

import com.exammanagement.onlineexam.entity.ExamAttemptStatus;
import io.swagger.v3.oas.annotations.media.Schema;

import java.time.Instant;

@Schema(description = "A student who has started an exam")
public record TeacherExamParticipantResponse(

        Long attemptId,
        Long studentId,
        String firstName,
        String lastName,
        String username,
        ExamAttemptStatus status,
        Instant startedAt,
        Instant expiresAt,
        Instant submittedAt

) {
}
