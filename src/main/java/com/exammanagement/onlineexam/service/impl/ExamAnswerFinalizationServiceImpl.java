package com.exammanagement.onlineexam.service.impl;

import com.exammanagement.onlineexam.entity.ExamAnswer;
import com.exammanagement.onlineexam.entity.ExamAttempt;
import com.exammanagement.onlineexam.entity.ExamQuestion;

import com.exammanagement.onlineexam.mapper.ExamAnswerMapper;

import com.exammanagement.onlineexam.repository.ExamAnswerRepository;
import com.exammanagement.onlineexam.repository.ExamQuestionRepository;

import com.exammanagement.onlineexam.service.ExamAnswerFinalizationService;

import lombok.RequiredArgsConstructor;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

@Service
@RequiredArgsConstructor
public class ExamAnswerFinalizationServiceImpl
        implements ExamAnswerFinalizationService {

    private final ExamQuestionRepository examQuestionRepository;
    private final ExamAnswerRepository examAnswerRepository;
    private final ExamAnswerMapper examAnswerMapper;

    @Override
    @Transactional(propagation = Propagation.MANDATORY)
    public void fillUnansweredQuestions(
            ExamAttempt attempt,
            Instant finalizedAt
    ) {

        List<ExamQuestion> examQuestions =
                examQuestionRepository
                        .findAllByExam_IdOrderByIdAsc(
                                attempt.getExam().getId()
                        );

        List<ExamAnswer> existingAnswers =
                examAnswerRepository
                        .findAllByAttempt_IdOrderByExamQuestion_IdAsc(
                                attempt.getId()
                        );

        Set<Long> existingExamQuestionIds = new HashSet<>();

        for (ExamAnswer answer : existingAnswers) {
            existingExamQuestionIds.add(
                    answer.getExamQuestion().getId()
            );
        }

        List<ExamAnswer> missingAnswers = new ArrayList<>();

        for (ExamQuestion examQuestion : examQuestions) {

            if (existingExamQuestionIds.add(examQuestion.getId())) {

                ExamAnswer unanswered = examAnswerMapper.toEntity(
                        attempt,
                        examQuestion
                );

                unanswered.setSelectedOption(null);
                unanswered.setEssayAnswer(null);
                unanswered.setUpdatedAt(finalizedAt);

                missingAnswers.add(unanswered);
            }
        }

        if (!missingAnswers.isEmpty()) {
            examAnswerRepository.saveAll(missingAnswers);
        }
    }
}
