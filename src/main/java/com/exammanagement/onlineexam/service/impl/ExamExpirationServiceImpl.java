package com.exammanagement.onlineexam.service.impl;

import com.exammanagement.onlineexam.entity.ExamAttemptStatus;
import com.exammanagement.onlineexam.repository.ExamAttemptRepository;
import com.exammanagement.onlineexam.service.ExamExpirationService;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;

@Slf4j
@Service
@RequiredArgsConstructor
public class ExamExpirationServiceImpl
        implements ExamExpirationService {

    private final ExamAttemptRepository examAttemptRepository;

    @Override
    @Transactional
    @Scheduled(
            fixedDelayString = "${app.exam.expiration-check-delay-ms:10000}"
    )
    public void expireOverdueAttempts() {

        Instant serverTime = Instant.now();

        int expiredCount =
                examAttemptRepository.markOverdueAttemptsExpired(
                        ExamAttemptStatus.IN_PROGRESS,
                        ExamAttemptStatus.EXPIRED,
                        serverTime
                );

        if (expiredCount > 0) {
            log.info(
                    "Automatically expired {} exam attempt(s)",
                    expiredCount
            );
        }
    }
}
