package com.exammanagement.onlineexam.service.impl;

import com.exammanagement.onlineexam.dto.request.SaveExamAnswerRequest;
import com.exammanagement.onlineexam.dto.response.ExamAnswerResponse;
import com.exammanagement.onlineexam.dto.response.ExamAttemptResponse;
import com.exammanagement.onlineexam.dto.response.ExamAttemptStatusResponse;
import com.exammanagement.onlineexam.dto.response.StudentExamQuestionOptionResponse;
import com.exammanagement.onlineexam.dto.response.StudentExamQuestionResponse;
import com.exammanagement.onlineexam.dto.response.StudentExamQuestionsResponse;

import com.exammanagement.onlineexam.entity.CourseEnrollment;
import com.exammanagement.onlineexam.entity.Exam;
import com.exammanagement.onlineexam.entity.ExamAnswer;
import com.exammanagement.onlineexam.entity.ExamAttempt;
import com.exammanagement.onlineexam.entity.ExamAttemptStatus;
import com.exammanagement.onlineexam.entity.ExamQuestion;
import com.exammanagement.onlineexam.entity.Question;
import com.exammanagement.onlineexam.entity.QuestionOption;
import com.exammanagement.onlineexam.entity.QuestionType;
import com.exammanagement.onlineexam.entity.User;

import com.exammanagement.onlineexam.mapper.ExamAnswerMapper;
import com.exammanagement.onlineexam.mapper.ExamAttemptMapper;

import com.exammanagement.onlineexam.repository.CourseEnrollmentRepository;
import com.exammanagement.onlineexam.repository.ExamAnswerRepository;
import com.exammanagement.onlineexam.repository.ExamAttemptRepository;
import com.exammanagement.onlineexam.repository.ExamQuestionRepository;
import com.exammanagement.onlineexam.repository.ExamRepository;
import com.exammanagement.onlineexam.repository.QuestionOptionRepository;

import com.exammanagement.onlineexam.service.StudentExamAttemptService;

import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.time.Instant;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
@RequiredArgsConstructor
public class StudentExamAttemptServiceImpl
        implements StudentExamAttemptService {

    private final CourseEnrollmentRepository courseEnrollmentRepository;
    private final ExamRepository examRepository;
    private final ExamQuestionRepository examQuestionRepository;
    private final ExamAttemptRepository examAttemptRepository;
    private final QuestionOptionRepository questionOptionRepository;
    private final ExamAnswerRepository examAnswerRepository;

    private final ExamAttemptMapper examAttemptMapper;
    private final ExamAnswerMapper examAnswerMapper;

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

    @Override
    @Transactional(noRollbackFor = ResponseStatusException.class)
    public StudentExamQuestionsResponse getAttemptQuestions(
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

        if (attempt.getStatus() != ExamAttemptStatus.IN_PROGRESS) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Exam attempt is not active"
            );
        }

        Instant serverTime = Instant.now();

        if (!serverTime.isBefore(attempt.getExpiresAt())) {

            attempt.setStatus(ExamAttemptStatus.EXPIRED);

            examAttemptRepository.save(attempt);

            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Exam attempt has expired"
            );
        }

        Long examId = attempt.getExam().getId();

        List<ExamQuestion> examQuestions =
                examQuestionRepository
                        .findAllByExam_IdOrderByIdAsc(examId);

        List<Long> questionIds = examQuestions.stream()
                .map(examQuestion ->
                        examQuestion.getQuestion().getId()
                )
                .toList();

        List<QuestionOption> questionOptions =
                questionIds.isEmpty()
                        ? List.of()
                        : questionOptionRepository
                        .findAllByQuestion_IdInOrderByIdAsc(
                                questionIds
                        );

        Map<Long, List<StudentExamQuestionOptionResponse>>
                optionsByQuestionId = new HashMap<>();

        for (QuestionOption option : questionOptions) {

            Long questionId = option.getQuestion().getId();

            StudentExamQuestionOptionResponse optionResponse =
                    new StudentExamQuestionOptionResponse(
                            option.getId(),
                            option.getOptionText()
                    );

            optionsByQuestionId
                    .computeIfAbsent(
                            questionId,
                            key -> new ArrayList<>()
                    )
                    .add(optionResponse);
        }

        List<StudentExamQuestionResponse> questionResponses =
                new ArrayList<>();

        for (int i = 0; i < examQuestions.size(); i++) {

            Question question =
                    examQuestions.get(i).getQuestion();

            StudentExamQuestionResponse questionResponse =
                    new StudentExamQuestionResponse(
                            question.getId(),
                            i + 1,
                            question.getTitle(),
                            question.getQuestionText(),
                            question.getType(),
                            optionsByQuestionId.getOrDefault(
                                    question.getId(),
                                    List.of()
                            )
                    );

            questionResponses.add(questionResponse);
        }

        return new StudentExamQuestionsResponse(
                attempt.getId(),
                attempt.getStatus(),
                questionResponses
        );
    }

    @Override
    @Transactional(noRollbackFor = ResponseStatusException.class)
    public ExamAnswerResponse saveAnswer(
            Long attemptId,
            Long questionId,
            String authenticatedUsername,
            SaveExamAnswerRequest request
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

        if (attempt.getStatus() != ExamAttemptStatus.IN_PROGRESS) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Exam attempt is not active"
            );
        }

        Instant currentTime = Instant.now();

        if (!currentTime.isBefore(attempt.getExpiresAt())) {

            attempt.setStatus(ExamAttemptStatus.EXPIRED);
            examAttemptRepository.save(attempt);

            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Exam attempt has expired"
            );
        }

        Long examId = attempt.getExam().getId();

        ExamQuestion examQuestion = examQuestionRepository
                .findByExam_IdAndQuestion_Id(
                        examId,
                        questionId
                )
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Question not found in this exam"
                ));

        QuestionType questionType =
                examQuestion.getQuestion().getType();

        QuestionOption selectedOption = null;
        String essayText = null;

        if (questionType == QuestionType.MULTIPLE_CHOICE) {

            if (
                    request.selectedOptionId() == null
                            || request.essayAnswer() != null
            ) {
                throw new ResponseStatusException(
                        HttpStatus.BAD_REQUEST,
                        "Multiple-choice answers require only selectedOptionId"
                );
            }

            selectedOption = questionOptionRepository
                    .findByIdAndQuestion_Id(
                            request.selectedOptionId(),
                            questionId
                    )
                    .orElseThrow(() -> new ResponseStatusException(
                            HttpStatus.BAD_REQUEST,
                            "Selected option does not belong to this question"
                    ));

        } else if (questionType == QuestionType.ESSAY) {

            if (
                    request.selectedOptionId() != null
                            || request.essayAnswer() == null
                            || request.essayAnswer().isBlank()
            ) {
                throw new ResponseStatusException(
                        HttpStatus.BAD_REQUEST,
                        "Essay answers require only a nonblank essayAnswer"
                );
            }

            essayText = request.essayAnswer().trim();

        } else {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Unsupported question type"
            );
        }

        Instant savedAt = Instant.now();

        if (!savedAt.isBefore(attempt.getExpiresAt())) {

            attempt.setStatus(ExamAttemptStatus.EXPIRED);
            examAttemptRepository.save(attempt);

            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Exam attempt has expired"
            );
        }

        ExamAnswer answer = examAnswerRepository
                .findByAttempt_IdAndExamQuestion_Id(
                        attemptId,
                        examQuestion.getId()
                )
                .orElseGet(() -> examAnswerMapper.toEntity(
                        attempt,
                        examQuestion
                ));

        if (questionType == QuestionType.MULTIPLE_CHOICE) {

            examAnswerMapper.updateMultipleChoiceAnswer(
                    answer,
                    selectedOption,
                    savedAt
            );

        } else {

            examAnswerMapper.updateEssayAnswer(
                    answer,
                    essayText,
                    savedAt
            );
        }

        ExamAnswer savedAnswer =
                examAnswerRepository.saveAndFlush(answer);

        return examAnswerMapper.toResponse(savedAnswer);
    }


    @Override
    @Transactional(noRollbackFor = ResponseStatusException.class)
    public List<ExamAnswerResponse> getSavedAnswers(
            Long attemptId,
            String authenticatedUsername
    ) {

        //Find the attempt belonging to the logged-in student.
        ExamAttempt attempt = examAttemptRepository
                .findByIdAndStudent_Username(
                        attemptId,
                        authenticatedUsername
                )
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Exam attempt not found"
                ));

        //Submitted or already expired attempts cannot resume.
        if (attempt.getStatus() != ExamAttemptStatus.IN_PROGRESS) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Exam attempt is not active"
            );
        }

        //Check current server time.
        Instant serverTime = Instant.now();

        if (!serverTime.isBefore(attempt.getExpiresAt())) {

            attempt.setStatus(ExamAttemptStatus.EXPIRED);

            examAttemptRepository.save(attempt);

            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Exam attempt has expired"
            );
        }

        //Retrieve all previously saved answers.
        List<ExamAnswer> answers = examAnswerRepository
                .findAllByAttempt_IdOrderByExamQuestion_IdAsc(
                        attemptId
                );

        //Convert entities into safe response DTOs.
        return answers.stream()
                .map(examAnswerMapper::toResponse)
                .toList();
    }
}
