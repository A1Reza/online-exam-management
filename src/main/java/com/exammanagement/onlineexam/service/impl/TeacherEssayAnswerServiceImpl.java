package com.exammanagement.onlineexam.service.impl;

import com.exammanagement.onlineexam.dto.response.TeacherAttemptEssayAnswersResponse;
import com.exammanagement.onlineexam.dto.response.TeacherEssayAnswerResponse;

import com.exammanagement.onlineexam.entity.ExamAnswer;
import com.exammanagement.onlineexam.entity.ExamAttempt;
import com.exammanagement.onlineexam.entity.ExamAttemptStatus;
import com.exammanagement.onlineexam.entity.ExamQuestion;
import com.exammanagement.onlineexam.entity.Question;
import com.exammanagement.onlineexam.entity.QuestionType;
import com.exammanagement.onlineexam.entity.User;

import com.exammanagement.onlineexam.repository.CourseRepository;
import com.exammanagement.onlineexam.repository.ExamRepository;
import com.exammanagement.onlineexam.repository.ExamAttemptRepository;
import com.exammanagement.onlineexam.repository.ExamAnswerRepository;
import com.exammanagement.onlineexam.repository.ExamQuestionRepository;

import com.exammanagement.onlineexam.service.TeacherEssayAnswerService;

import lombok.RequiredArgsConstructor;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
@RequiredArgsConstructor
public class TeacherEssayAnswerServiceImpl
        implements TeacherEssayAnswerService {

    private final CourseRepository courseRepository;
    private final ExamRepository examRepository;
    private final ExamAttemptRepository examAttemptRepository;
    private final ExamAnswerRepository examAnswerRepository;
    private final ExamQuestionRepository examQuestionRepository;

    @Override
    @Transactional(readOnly = true)
    public TeacherAttemptEssayAnswersResponse getEssayAnswers(
            Long courseId,
            Long examId,
            Long attemptId,
            String authenticatedUsername
    ) {

        courseRepository
                .findByIdAndTeacher_Username(
                        courseId,
                        authenticatedUsername
                )
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Course not found or not assigned to you"
                ));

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

        ExamAttempt attempt = examAttemptRepository
                .findById(attemptId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Exam attempt not found"
                ));

        if (!attempt.getExam().getId().equals(examId)) {
            throw new ResponseStatusException(
                    HttpStatus.NOT_FOUND,
                    "Exam attempt not found in this exam"
            );
        }

        ExamAttemptStatus status = attempt.getStatus();

        if (status != ExamAttemptStatus.SUBMITTED
                && status != ExamAttemptStatus.EXPIRED) {

            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Essay answers are available only after exam completion"
            );
        }

        List<ExamQuestion> examQuestions =
                examQuestionRepository
                        .findAllByExam_IdOrderByIdAsc(examId);

        List<ExamAnswer> savedAnswers =
                examAnswerRepository
                        .findAllByAttempt_IdOrderByExamQuestion_IdAsc(
                                attemptId
                        );

        Map<Long, ExamAnswer> answersByExamQuestionId =
                new HashMap<>();

        for (ExamAnswer answer : savedAnswers) {

            answersByExamQuestionId.put(
                    answer.getExamQuestion().getId(),
                    answer
            );
        }

        List<TeacherEssayAnswerResponse> essayAnswers =
                new ArrayList<>();

        for (ExamQuestion examQuestion : examQuestions) {

            Question question = examQuestion.getQuestion();

            if (question.getType() != QuestionType.ESSAY) {
                continue;
            }

            ExamAnswer savedAnswer =
                    answersByExamQuestionId.get(
                            examQuestion.getId()
                    );

            String essayText = savedAnswer == null
                    ? null
                    : savedAnswer.getEssayAnswer();

            TeacherEssayAnswerResponse response =
                    new TeacherEssayAnswerResponse(
                            examQuestion.getId(),
                            question.getId(),
                            question.getTitle(),
                            question.getQuestionText(),
                            examQuestion.getPoints(),
                            essayText,
                            savedAnswer == null
                                    ? null
                                    : savedAnswer.getAwardedPoints()
                    );

            essayAnswers.add(response);
        }

        User student = attempt.getStudent();

        return new TeacherAttemptEssayAnswersResponse(
                examId,
                attempt.getId(),
                student.getId(),
                student.getFirstName(),
                student.getLastName(),
                student.getUsername(),
                status,
                essayAnswers.size(),
                essayAnswers
        );
    }
}
