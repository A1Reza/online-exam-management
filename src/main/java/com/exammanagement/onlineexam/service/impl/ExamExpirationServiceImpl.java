package com.exammanagement.onlineexam.service.impl;

import com.exammanagement.onlineexam.entity.ExamAttempt;
import com.exammanagement.onlineexam.entity.ExamAttemptStatus;

import com.exammanagement.onlineexam.repository.ExamAttemptRepository;

import com.exammanagement.onlineexam.service.ExamAnswerFinalizationService;
import com.exammanagement.onlineexam.service.ExamExpirationService;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

import org.springframework.data.domain.PageRequest;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.List;

@Slf4j
@Service
@RequiredArgsConstructor
public class ExamExpirationServiceImpl
        implements ExamExpirationService {

    private static final int BATCH_SIZE = 50;

    private final ExamAttemptRepository examAttemptRepository;
    private final ExamAnswerFinalizationService finalizationService;

    @Override
    @Transactional
    @Scheduled(
            fixedDelayString =
                    "${app.exam.expiration-check-delay-ms:10000}"
    )
    public void expireOverdueAttempts() {

        Instant serverTime = Instant.now();

        //Lock a limited number of overdue attempts.
        List<ExamAttempt> overdueAttempts =
                examAttemptRepository.findOverdueAttemptsForUpdate(
                        ExamAttemptStatus.IN_PROGRESS,
                        serverTime,
                        PageRequest.of(0, BATCH_SIZE)
                );

        //Create missing answers and expire attempts.
        for (ExamAttempt attempt : overdueAttempts) {

            finalizationService.fillUnansweredQuestions(
                    attempt,
                    serverTime
            );

            attempt.setStatus(ExamAttemptStatus.EXPIRED);
        }

        //Persist changes within the same transaction.
        if (!overdueAttempts.isEmpty()) {

            examAttemptRepository.saveAllAndFlush(
                    overdueAttempts
            );

            log.info(
                    "Automatically expired {} exam attempt(s)",
                    overdueAttempts.size()
            );
        }
    }
}
