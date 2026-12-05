package com.exammanagement.onlineexam.service;

import com.exammanagement.onlineexam.dto.request.CreateEssayQuestionRequest;
import com.exammanagement.onlineexam.dto.request.CreateMultipleChoiceQuestionRequest;
import com.exammanagement.onlineexam.dto.response.QuestionResponse;

public interface TeacherQuestionService {

    QuestionResponse createMultipleChoiceQuestion(
            Long courseId,
            String authenticatedUsername,
            CreateMultipleChoiceQuestionRequest request
    );

    QuestionResponse createEssayQuestion(
            Long courseId,
            String authenticatedUsername,
            CreateEssayQuestionRequest request
    );
}
