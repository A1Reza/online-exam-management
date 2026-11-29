package com.exammanagement.onlineexam.service;

import com.exammanagement.onlineexam.dto.request.CreateExamRequest;
import com.exammanagement.onlineexam.dto.request.UpdateExamRequest;
import com.exammanagement.onlineexam.dto.response.ExamResponse;

import java.util.List;

public interface TeacherExamService {

    ExamResponse createExam(
            Long courseId,
            String authenticatedUsername,
            CreateExamRequest request
    );

    List<ExamResponse> getCreatedExams(
            Long courseId,
            String authenticatedUsername
    );

    ExamResponse updateExam(
            Long courseId,
            Long examId,
            String authenticatedUsername,
            UpdateExamRequest request
    );

    void deleteExam(
            Long courseId,
            Long examId,
            String authenticatedUsername
    );
}
