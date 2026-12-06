package com.exammanagement.onlineexam.service;

import com.exammanagement.onlineexam.dto.request.CreateEssayQuestionRequest;
import com.exammanagement.onlineexam.dto.request.CreateMultipleChoiceQuestionRequest;
import com.exammanagement.onlineexam.dto.request.UpdateEssayQuestionRequest;
import com.exammanagement.onlineexam.dto.request.UpdateMultipleChoiceQuestionRequest;
import com.exammanagement.onlineexam.dto.response.QuestionResponse;

import java.util.List;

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

    List<QuestionResponse> getCreatedQuestions(
            Long courseId,
            String authenticatedUsername
    );

    QuestionResponse updateMultipleChoiceQuestion(
            Long courseId,
            Long questionId,
            String authenticatedUsername,
            UpdateMultipleChoiceQuestionRequest request
    );

    QuestionResponse updateEssayQuestion(
            Long courseId,
            Long questionId,
            String authenticatedUsername,
            UpdateEssayQuestionRequest request
    );

    void deleteQuestion(
            Long courseId,
            Long questionId,
            String authenticatedUsername
    );
}
