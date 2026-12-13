package com.exammanagement.onlineexam.service;

import com.exammanagement.onlineexam.dto.response.ExamAttemptResponse;
import com.exammanagement.onlineexam.dto.response.ExamAttemptStatusResponse;

public interface StudentExamAttemptService {

    ExamAttemptResponse startExam(
            Long courseId,
            Long examId,
            String authenticatedUsername
    );

    ExamAttemptStatusResponse getAttemptStatus(
            Long attemptId,
            String authenticatedUsername
    );
}
