package com.exammanagement.onlineexam.service.impl;

import com.exammanagement.onlineexam.dto.response.ExamAttemptResponse;
import com.exammanagement.onlineexam.entity.CourseEnrollment;
import com.exammanagement.onlineexam.entity.Exam;
import com.exammanagement.onlineexam.entity.ExamAttempt;
import com.exammanagement.onlineexam.entity.User;
import com.exammanagement.onlineexam.mapper.ExamAttemptMapper;
import com.exammanagement.onlineexam.repository.CourseEnrollmentRepository;
import com.exammanagement.onlineexam.repository.ExamAttemptRepository;
import com.exammanagement.onlineexam.repository.ExamQuestionRepository;
import com.exammanagement.onlineexam.repository.ExamRepository;
import com.exammanagement.onlineexam.service.StudentExamAttemptService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;
import com.exammanagement.onlineexam.dto.response.ExamAttemptStatusResponse;
import com.exammanagement.onlineexam.entity.ExamAttemptStatus;
import java.time.Instant;

@Service
@RequiredArgsConstructor
public class StudentExamAttemptServiceImpl
        implements StudentExamAttemptService {

    private final CourseEnrollmentRepository courseEnrollmentRepository;
    private final ExamRepository examRepository;
    private final ExamQuestionRepository examQuestionRepository;
    private final ExamAttemptRepository examAttemptRepository;

    private final ExamAttemptMapper examAttemptMapper;

    @Override
    @Transactional
    public ExamAttemptResponse startExam(
            Long courseId,
            Long examId,
            String authenticatedUsername
    ) {

        CourseEnrollment enrollment = courseEnrollmentRepository
                .findByCourse_IdAndStudent_Username(
                        courseId,
                        authenticatedUsername
                )
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Course not found or student is not enrolled"
                ));

        User student = enrollment.getStudent();

        Exam exam = examRepository
                .findByIdAndCourse_Id(
                        examId,
                        courseId
                )
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Exam not found in this course"
                ));

        boolean alreadyStarted = examAttemptRepository
                .existsByExam_IdAndStudent_Id(
                        examId,
                        student.getId()
                );

        if (alreadyStarted) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Student has already started this exam"
            );
        }

        boolean hasQuestions = examQuestionRepository
                .existsByExam_Id(examId);

        if (!hasQuestions) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Exam has no questions and cannot be started"
            );
        }

        Integer durationMinutes = exam.getDurationMinutes();

        if (durationMinutes == null || durationMinutes <= 0) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Exam duration is invalid"
            );
        }

        Instant startedAt = Instant.now();

        ExamAttempt attempt = examAttemptMapper.toEntity(
                exam,
                student,
                startedAt
        );

        ExamAttempt savedAttempt =
                examAttemptRepository.saveAndFlush(attempt);

        return examAttemptMapper.toResponse(savedAttempt);
    }


    @Override
    @Transactional
    public ExamAttemptStatusResponse getAttemptStatus(
            Long attemptId,
            String authenticatedUsername
    ) {

        ExamAttempt attempt = examAttemptRepository
                .findByIdAndStudent_Username(
                        attemptId,
                        authenticatedUsername
                )
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Exam attempt not found"
                ));

        Instant serverTime = Instant.now();

        if (
                attempt.getStatus() == ExamAttemptStatus.IN_PROGRESS
                        && !serverTime.isBefore(attempt.getExpiresAt())
        ) {

            attempt.setStatus(ExamAttemptStatus.EXPIRED);

            examAttemptRepository.save(attempt);
        }

        return examAttemptMapper.toStatusResponse(
                attempt,
                serverTime
        );
    }

}
