package com.exammanagement.onlineexam.service;

import com.exammanagement.onlineexam.dto.response.TeacherAttemptEssayAnswersResponse;

public interface TeacherEssayAnswerService {

    TeacherAttemptEssayAnswersResponse getEssayAnswers(
            Long courseId,
            Long examId,
            Long attemptId,
            String authenticatedUsername
    );
}
