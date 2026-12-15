package com.exammanagement.onlineexam.service.impl;

import com.exammanagement.onlineexam.entity.ExamAnswer;
import com.exammanagement.onlineexam.entity.ExamAttempt;
import com.exammanagement.onlineexam.entity.ExamQuestion;
import com.exammanagement.onlineexam.entity.QuestionOption;
import com.exammanagement.onlineexam.entity.QuestionType;

import com.exammanagement.onlineexam.mapper.ExamAnswerMapper;

import com.exammanagement.onlineexam.repository.ExamAnswerRepository;
import com.exammanagement.onlineexam.repository.ExamQuestionRepository;
import com.exammanagement.onlineexam.repository.QuestionOptionRepository;

import com.exammanagement.onlineexam.service.ExamAnswerFinalizationService;

import lombok.RequiredArgsConstructor;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
@RequiredArgsConstructor
public class ExamAnswerFinalizationServiceImpl
        implements ExamAnswerFinalizationService {

    private final ExamQuestionRepository examQuestionRepository;
    private final ExamAnswerRepository examAnswerRepository;
    private final QuestionOptionRepository questionOptionRepository;
    private final ExamAnswerMapper examAnswerMapper;

    @Override
    @Transactional(propagation = Propagation.MANDATORY)
    public void fillUnansweredQuestions(
            ExamAttempt attempt,
            Instant finalizedAt
    ) {

        //Load all questions in this exam.
        List<ExamQuestion> examQuestions =
                examQuestionRepository
                        .findAllByExam_IdOrderByIdAsc(
                                attempt.getExam().getId()
                        );

        //Load the student's previously saved answers.
        List<ExamAnswer> existingAnswers =
                examAnswerRepository
                        .findAllByAttempt_IdOrderByExamQuestion_IdAsc(
                                attempt.getId()
                        );

        //Index existing answers by ExamQuestion ID.
        Map<Long, ExamAnswer> answersByExamQuestionId =
                new HashMap<>();

        for (ExamAnswer answer : existingAnswers) {

            answersByExamQuestionId.put(
                    answer.getExamQuestion().getId(),
                    answer
            );
        }

        //Collect multiple-choice question IDs.
        List<Long> multipleChoiceQuestionIds = examQuestions
                .stream()
                .filter(examQuestion ->
                        examQuestion.getQuestion().getType()
                                == QuestionType.MULTIPLE_CHOICE
                )
                .map(examQuestion ->
                        examQuestion.getQuestion().getId()
                )
                .distinct()
                .toList();

        //Fetch options for all MCQ questions.
        List<QuestionOption> options =
                multipleChoiceQuestionIds.isEmpty()
                        ? List.of()
                        : questionOptionRepository
                        .findAllByQuestion_IdInOrderByIdAsc(
                                multipleChoiceQuestionIds
                        );

        //Build a map of the correct option for each MCQ.
        Map<Long, Long> correctOptionIds = new HashMap<>();

        for (QuestionOption option : options) {

            if (option.isCorrect()) {

                Long questionId = option.getQuestion().getId();

                Long previousCorrectOption =
                        correctOptionIds.putIfAbsent(
                                questionId,
                                option.getId()
                        );

                if (previousCorrectOption != null) {
                    throw new IllegalStateException(
                            "More than one correct option for question "
                                    + questionId
                    );
                }
            }
        }

        //Prepare all answers, including unanswered questions.
        List<ExamAnswer> answersToSave = new ArrayList<>();

        for (ExamQuestion examQuestion : examQuestions) {

            Long examQuestionId = examQuestion.getId();

            ExamAnswer answer =
                    answersByExamQuestionId.get(examQuestionId);

            //Create an empty row if no answer exists.
            if (answer == null) {

                answer = examAnswerMapper.toEntity(
                        attempt,
                        examQuestion
                );

                answer.setSelectedOption(null);
                answer.setEssayAnswer(null);
                answer.setUpdatedAt(finalizedAt);

                answersByExamQuestionId.put(
                        examQuestionId,
                        answer
                );
            }

            QuestionType questionType =
                    examQuestion.getQuestion().getType();

            //Automatically grade multiple-choice questions.
            if (questionType == QuestionType.MULTIPLE_CHOICE) {

                Long questionId =
                        examQuestion.getQuestion().getId();

                Long correctOptionId =
                        correctOptionIds.get(questionId);

                if (correctOptionId == null) {
                    throw new IllegalStateException(
                            "No correct option found for question "
                                    + questionId
                    );
                }

                Long selectedOptionId =
                        answer.getSelectedOption() == null
                                ? null
                                : answer.getSelectedOption().getId();

                boolean isCorrect =
                        correctOptionId.equals(selectedOptionId);

                BigDecimal awardedPoints =
                        isCorrect
                                ? examQuestion.getPoints()
                                : BigDecimal.ZERO.setScale(2);

                answer.setAwardedPoints(awardedPoints);
            }

            //Essays remain ungraded.
            else if (questionType == QuestionType.ESSAY) {
                // Leave awardedPoints unchanged.
            }

            else {
                throw new IllegalStateException(
                        "Unsupported question type: "
                                + questionType
                );
            }

            answersToSave.add(answer);
        }

        //Persist missing answers and MCQ grades together.
        examAnswerRepository.saveAllAndFlush(
                answersToSave
        );
    }
}
