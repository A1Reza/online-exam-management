package com.exammanagement.onlineexam.service;

import com.exammanagement.onlineexam.dto.response.StudentExamResultResponse;

public interface StudentExamResultService {

    StudentExamResultResponse getFinalResult(
            Long attemptId,
            String authenticatedUsername
    );
}
