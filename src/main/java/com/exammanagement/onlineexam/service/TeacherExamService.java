package com.exammanagement.onlineexam.service;

import com.exammanagement.onlineexam.dto.request.CreateExamRequest;
import com.exammanagement.onlineexam.dto.response.ExamResponse;

public interface TeacherExamService {

    ExamResponse createExam(
            Long courseId,
            String authenticatedUsername,
            CreateExamRequest request
    );
}
