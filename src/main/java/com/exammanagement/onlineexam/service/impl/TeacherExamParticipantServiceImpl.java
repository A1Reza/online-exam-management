package com.exammanagement.onlineexam.service.impl;

import com.exammanagement.onlineexam.dto.response.TeacherExamParticipantResponse;
import com.exammanagement.onlineexam.dto.response.TeacherExamParticipantsResponse;

import com.exammanagement.onlineexam.entity.ExamAttempt;
import com.exammanagement.onlineexam.entity.ExamAttemptStatus;
import com.exammanagement.onlineexam.entity.User;

import com.exammanagement.onlineexam.repository.CourseRepository;
import com.exammanagement.onlineexam.repository.ExamAttemptRepository;
import com.exammanagement.onlineexam.repository.ExamRepository;

import com.exammanagement.onlineexam.service.TeacherExamParticipantService;

import lombok.RequiredArgsConstructor;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@Service
@RequiredArgsConstructor
public class TeacherExamParticipantServiceImpl
        implements TeacherExamParticipantService {

    private final CourseRepository courseRepository;
    private final ExamRepository examRepository;
    private final ExamAttemptRepository examAttemptRepository;

    @Override
    @Transactional(readOnly = true)
    public TeacherExamParticipantsResponse getParticipants(
            Long courseId,
            Long examId,
            String authenticatedUsername
    ) {

        //Check that the course belongs to this teacher.
        courseRepository
                .findByIdAndTeacher_Username(
                        courseId,
                        authenticatedUsername
                )
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Course not found or not assigned to you"
                ));

        //Check exam ownership and course.
        examRepository
                .findByIdAndCourse_IdAndCreatedByTeacher_Username(
                        examId,
                        courseId,
                        authenticatedUsername
                )
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Exam not found or not created by you in this course"
                ));

        //Retrieve all students who started the exam.
        List<ExamAttempt> attempts = examAttemptRepository
                .findAllByExam_IdOrderByIdAsc(examId);

        //Convert attempts to participant DTOs.
        List<TeacherExamParticipantResponse> participants =
                attempts.stream()
                        .map(attempt -> {

                            User student = attempt.getStudent();

                            return new TeacherExamParticipantResponse(
                                    attempt.getId(),
                                    student.getId(),
                                    student.getFirstName(),
                                    student.getLastName(),
                                    student.getUsername(),
                                    attempt.getStatus(),
                                    attempt.getStartedAt(),
                                    attempt.getExpiresAt(),
                                    attempt.getSubmittedAt()
                            );
                        })
                        .toList();

        //Count submitted and expired attempts.
        long completedCount = attempts.stream()
                .filter(attempt ->
                        attempt.getStatus() == ExamAttemptStatus.SUBMITTED
                                || attempt.getStatus() == ExamAttemptStatus.EXPIRED
                )
                .count();

        //Return the summary.
        return new TeacherExamParticipantsResponse(
                examId,
                participants.size(),
                completedCount,
                participants
        );
    }
}
