package com.exammanagement.onlineexam.service;

import com.exammanagement.onlineexam.dto.request.AddExamQuestionRequest;
import com.exammanagement.onlineexam.dto.request.UpdateExamQuestionPointsRequest;
import com.exammanagement.onlineexam.dto.response.ExamQuestionResponse;
import com.exammanagement.onlineexam.dto.response.ExamQuestionsResponse;

public interface TeacherExamQuestionService {

    ExamQuestionResponse addQuestionToExam(
            Long courseId,
            Long examId,
            String authenticatedUsername,
            AddExamQuestionRequest request
    );

    ExamQuestionsResponse getExamQuestions(
            Long courseId,
            Long examId,
            String authenticatedUsername
    );

    ExamQuestionResponse updateExamQuestionPoints(
            Long courseId,
            Long examId,
            Long examQuestionId,
            String authenticatedUsername,
            UpdateExamQuestionPointsRequest request
    );

    void removeQuestionFromExam(
            Long courseId,
            Long examId,
            Long examQuestionId,
            String authenticatedUsername
    );
}
