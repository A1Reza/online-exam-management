package com.exammanagement.onlineexam.mapper;

import com.exammanagement.onlineexam.dto.response.ExamAttemptResponse;
import com.exammanagement.onlineexam.dto.response.ExamAttemptStatusResponse;
import com.exammanagement.onlineexam.dto.response.SubmitExamResponse;

import com.exammanagement.onlineexam.entity.Exam;
import com.exammanagement.onlineexam.entity.ExamAttempt;
import com.exammanagement.onlineexam.entity.ExamAttemptStatus;
import com.exammanagement.onlineexam.entity.User;

import org.springframework.stereotype.Component;

import java.time.Duration;
import java.time.Instant;

@Component
public class ExamAttemptMapper {

    public ExamAttempt toEntity(
            Exam exam,
            User student,
            Instant startedAt
    ) {

        ExamAttempt attempt = new ExamAttempt();

        attempt.setExam(exam);
        attempt.setStudent(student);
        attempt.setStatus(ExamAttemptStatus.IN_PROGRESS);
        attempt.setStartedAt(startedAt);

        attempt.setExpiresAt(
                startedAt.plus(
                        Duration.ofMinutes(
                                exam.getDurationMinutes()
                        )
                )
        );

        attempt.setSubmittedAt(null);

        return attempt;
    }

    public ExamAttemptResponse toResponse(
            ExamAttempt attempt
    ) {

        return new ExamAttemptResponse(
                attempt.getId(),
                attempt.getExam().getId(),
                attempt.getExam().getCourse().getId(),
                attempt.getStatus(),
                attempt.getStartedAt(),
                attempt.getExpiresAt()
        );
    }

    public ExamAttemptStatusResponse toStatusResponse(
            ExamAttempt attempt,
            Instant serverTime
    ) {

        long remainingSeconds = 0;

        if (attempt.getStatus() == ExamAttemptStatus.IN_PROGRESS) {

            long remainingMillis = Duration.between(
                    serverTime,
                    attempt.getExpiresAt()
            ).toMillis();

            remainingSeconds = Math.max(
                    0,
                    (remainingMillis + 999) / 1000
            );
        }

        return new ExamAttemptStatusResponse(
                attempt.getId(),
                attempt.getExam().getId(),
                attempt.getExam().getCourse().getId(),
                attempt.getStatus(),
                attempt.getStartedAt(),
                attempt.getExpiresAt(),
                serverTime,
                remainingSeconds
        );
    }

    public SubmitExamResponse toSubmitResponse(
            ExamAttempt attempt
    ) {

        return new SubmitExamResponse(
                attempt.getId(),
                attempt.getExam().getId(),
                attempt.getExam().getCourse().getId(),
                attempt.getStatus(),
                attempt.getSubmittedAt()
        );
    }
}
