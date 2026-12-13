package com.exammanagement.onlineexam.service;

import com.exammanagement.onlineexam.dto.response.ExamAttemptResponse;

public interface StudentExamAttemptService {

    ExamAttemptResponse startExam(
            Long courseId,
            Long examId,
            String authenticatedUsername
    );
}
