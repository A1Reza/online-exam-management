package com.exammanagement.onlineexam.service;

import com.exammanagement.onlineexam.dto.request.GradeEssayAnswerRequest;
import com.exammanagement.onlineexam.dto.response.TeacherEssayAnswerResponse;

public interface TeacherEssayGradingService {

    TeacherEssayAnswerResponse gradeEssayAnswer(
            Long courseId,
            Long examId,
            Long attemptId,
            Long examQuestionId,
            String authenticatedUsername,
            GradeEssayAnswerRequest request
    );
}
