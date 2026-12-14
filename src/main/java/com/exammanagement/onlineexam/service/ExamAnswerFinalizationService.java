package com.exammanagement.onlineexam.service;

import com.exammanagement.onlineexam.entity.ExamAttempt;

import java.time.Instant;

public interface ExamAnswerFinalizationService {

    void fillUnansweredQuestions(
            ExamAttempt attempt,
            Instant finalizedAt
    );
}
