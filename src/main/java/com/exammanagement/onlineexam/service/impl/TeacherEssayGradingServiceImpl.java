
package com.exammanagement.onlineexam.service.impl;

import com.exammanagement.onlineexam.dto.request.GradeEssayAnswerRequest;
import com.exammanagement.onlineexam.dto.response.TeacherEssayAnswerResponse;

import com.exammanagement.onlineexam.entity.ExamAnswer;
import com.exammanagement.onlineexam.entity.ExamAttempt;
import com.exammanagement.onlineexam.entity.ExamAttemptStatus;
import com.exammanagement.onlineexam.entity.ExamQuestion;
import com.exammanagement.onlineexam.entity.Question;
import com.exammanagement.onlineexam.entity.QuestionType;

import com.exammanagement.onlineexam.repository.CourseRepository;
import com.exammanagement.onlineexam.repository.ExamRepository;
import com.exammanagement.onlineexam.repository.ExamAnswerRepository;
import com.exammanagement.onlineexam.repository.ExamQuestionRepository;

import com.exammanagement.onlineexam.service.TeacherEssayGradingService;

import jakarta.persistence.EntityManager;
import jakarta.persistence.LockModeType;

import lombok.RequiredArgsConstructor;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.math.BigDecimal;

@Service
@RequiredArgsConstructor
public class TeacherEssayGradingServiceImpl
        implements TeacherEssayGradingService {

    private final CourseRepository courseRepository;
    private final ExamRepository examRepository;
    private final ExamQuestionRepository examQuestionRepository;
    private final ExamAnswerRepository examAnswerRepository;

    private final EntityManager entityManager;

    @Override
    @Transactional
    public TeacherEssayAnswerResponse gradeEssayAnswer(
            Long courseId,
            Long examId,
            Long attemptId,
            Long examQuestionId,
            String authenticatedUsername,
            GradeEssayAnswerRequest request
    ) {

        //Check course ownership.
        courseRepository
                .findByIdAndTeacher_Username(
                        courseId,
                        authenticatedUsername
                )
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Course not found or not assigned to you"
                ));

        //Check exam ownership.
        examRepository
                .findByIdAndCourse_IdAndCreatedByTeacher_Username(
                        examId,
                        courseId,
                        authenticatedUsername
                )
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Exam not found or not created by you"
                ));

        //Find and lock the attempt.
        ExamAttempt attempt = entityManager.find(
                ExamAttempt.class,
                attemptId,
                LockModeType.PESSIMISTIC_WRITE
        );

        if (attempt == null) {
            throw new ResponseStatusException(
                    HttpStatus.NOT_FOUND,
                    "Exam attempt not found"
            );
        }

        //Check attempt and exam association.
        if (!attempt.getExam().getId().equals(examId)) {
            throw new ResponseStatusException(
                    HttpStatus.NOT_FOUND,
                    "Attempt does not belong to this exam"
            );
        }

        //Only completed attempts can be graded.
        ExamAttemptStatus status = attempt.getStatus();

        if (
                status != ExamAttemptStatus.SUBMITTED
                        && status != ExamAttemptStatus.EXPIRED
        ) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Cannot grade an exam that is still in progress"
            );
        }

        //Find the exact question assignment.
        ExamQuestion examQuestion = examQuestionRepository
                .findByIdAndExam_Id(
                        examQuestionId,
                        examId
                )
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Question assignment not found in this exam"
                ));

        Question question = examQuestion.getQuestion();

        //Only essay questions support manual grading.
        if (question.getType() != QuestionType.ESSAY) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Manual grading is only available for essay questions"
            );
        }

        //Find the answer for this exact attempt and question.
        ExamAnswer answer = examAnswerRepository
                .findByAttempt_IdAndExamQuestion_Id(
                        attemptId,
                        examQuestionId
                )
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.CONFLICT,
                        "Finalized attempt is missing its essay answer record"
                ));

        //Read the maximum and requested points.
        BigDecimal maximumPoints = examQuestion.getPoints();
        BigDecimal awardedPoints = request.awardedPoints();

        //Prevent missing, negative or excessive grades.
        if (
                awardedPoints == null
                        || awardedPoints.signum() < 0
                        || awardedPoints.compareTo(maximumPoints) > 0
        ) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Awarded points must be between zero and "
                            + maximumPoints
            );
        }

        //An unanswered essay cannot receive positive points.
        String essayText = answer.getEssayAnswer();

        boolean unanswered =
                essayText == null || essayText.isBlank();

        if (unanswered && awardedPoints.signum() > 0) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "An unanswered essay cannot receive positive points"
            );
        }

        //Update only the manually awarded grade.
        answer.setAwardedPoints(awardedPoints);

        //Persist the grade.
        ExamAnswer savedAnswer =
                examAnswerRepository.saveAndFlush(answer);

        return new TeacherEssayAnswerResponse(
                examQuestion.getId(),
                question.getId(),
                question.getTitle(),
                question.getQuestionText(),
                maximumPoints,
                savedAnswer.getEssayAnswer(),
                savedAnswer.getAwardedPoints()
        );
    }
}
