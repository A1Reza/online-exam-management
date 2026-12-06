package com.exammanagement.onlineexam.service;

import com.exammanagement.onlineexam.dto.request.AddExamQuestionRequest;
import com.exammanagement.onlineexam.dto.response.ExamQuestionResponse;

public interface TeacherExamQuestionService {

    ExamQuestionResponse addQuestionToExam(
            Long courseId,
            Long examId,
            String authenticatedUsername,
            AddExamQuestionRequest request
    );
}
