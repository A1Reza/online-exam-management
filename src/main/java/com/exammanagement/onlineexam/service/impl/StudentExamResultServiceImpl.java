package com.exammanagement.onlineexam.service.impl;

import com.exammanagement.onlineexam.dto.response.StudentExamResultResponse;

import com.exammanagement.onlineexam.entity.ExamAnswer;
import com.exammanagement.onlineexam.entity.ExamAttempt;
import com.exammanagement.onlineexam.entity.ExamAttemptStatus;
import com.exammanagement.onlineexam.entity.ExamQuestion;

import com.exammanagement.onlineexam.repository.ExamAnswerRepository;
import com.exammanagement.onlineexam.repository.ExamAttemptRepository;
import com.exammanagement.onlineexam.repository.ExamQuestionRepository;

import com.exammanagement.onlineexam.service.StudentExamResultService;

import lombok.RequiredArgsConstructor;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
@RequiredArgsConstructor
public class StudentExamResultServiceImpl
        implements StudentExamResultService {

    private final ExamAttemptRepository examAttemptRepository;
    private final ExamQuestionRepository examQuestionRepository;
    private final ExamAnswerRepository examAnswerRepository;

    @Override
    @Transactional(readOnly = true)
    public StudentExamResultResponse getFinalResult(
            Long attemptId,
            String authenticatedUsername
    ) {

        //Find an attempt owned by this student.
        ExamAttempt attempt = examAttemptRepository
                .findByIdAndStudent_Username(
                        attemptId,
                        authenticatedUsername
                )
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Exam attempt not found"
                ));

        //The exam must be completed.
        ExamAttemptStatus status = attempt.getStatus();

        if (status != ExamAttemptStatus.SUBMITTED
                && status != ExamAttemptStatus.EXPIRED) {

            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Exam has not been completed yet"
            );
        }

        Long examId = attempt.getExam().getId();

        //Load all questions in this exam.
        List<ExamQuestion> examQuestions =
                examQuestionRepository
                        .findAllByExam_IdOrderByIdAsc(
                                examId
                        );

        if (examQuestions.isEmpty()) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Exam has no questions"
            );
        }

        //Load all saved answers and their grades.
        List<ExamAnswer> savedAnswers =
                examAnswerRepository
                        .findAllByAttempt_IdOrderByExamQuestion_IdAsc(
                                attemptId
                        );

        //Index answers by ExamQuestion ID.
        Map<Long, ExamAnswer> answersByQuestionId =
                new HashMap<>();

        for (ExamAnswer answer : savedAnswers) {

            Long examQuestionId =
                    answer.getExamQuestion().getId();

            ExamAnswer previousAnswer =
                    answersByQuestionId.putIfAbsent(
                            examQuestionId,
                            answer
                    );

            if (previousAnswer != null) {
                throw new ResponseStatusException(
                        HttpStatus.CONFLICT,
                        "Duplicate exam answer records found"
                );
            }
        }

        //Every exam question must have an answer row.
        if (savedAnswers.size() != examQuestions.size()) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Finalized exam has incomplete answer records"
            );
        }

        BigDecimal totalAwardedPoints =
                BigDecimal.ZERO.setScale(2);

        BigDecimal totalMaxPoints =
                BigDecimal.ZERO.setScale(2);

        //Check every grade and calculate the totals.
        for (ExamQuestion examQuestion : examQuestions) {

            ExamAnswer answer =
                    answersByQuestionId.get(
                            examQuestion.getId()
                    );

            if (answer == null) {
                throw new ResponseStatusException(
                        HttpStatus.CONFLICT,
                        "Finalized exam has incomplete answer records"
                );
            }

            BigDecimal maximumPoints =
                    examQuestion.getPoints();

            BigDecimal awardedPoints =
                    answer.getAwardedPoints();

            //Null means the question is not graded yet.
            if (awardedPoints == null) {
                throw new ResponseStatusException(
                        HttpStatus.CONFLICT,
                        "Exam grading is not complete yet"
                );
            }

            //Reject invalid or inconsistent grade data.
            if (maximumPoints == null
                    || maximumPoints.signum() <= 0
                    || awardedPoints.signum() < 0
                    || awardedPoints.compareTo(maximumPoints) > 0) {

                throw new ResponseStatusException(
                        HttpStatus.CONFLICT,
                        "Invalid exam grade data"
                );
            }

            totalAwardedPoints =
                    totalAwardedPoints.add(
                            awardedPoints
                    );

            totalMaxPoints =
                    totalMaxPoints.add(
                            maximumPoints
                    );
        }

        //Prevent division by zero.
        if (totalMaxPoints.signum() <= 0) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Total exam points must be greater than zero"
            );
        }

        //Calculate the result percentage.
        BigDecimal percentage = totalAwardedPoints
                .multiply(BigDecimal.valueOf(100))
                .divide(
                        totalMaxPoints,
                        2,
                        RoundingMode.HALF_UP
                );

        return new StudentExamResultResponse(
                attempt.getId(),
                examId,
                status,
                totalAwardedPoints,
                totalMaxPoints,
                percentage
        );
    }
}
