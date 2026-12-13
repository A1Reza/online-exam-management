package com.exammanagement.onlineexam.service;

import com.exammanagement.onlineexam.dto.response.ExamResponse;

import java.util.List;

public interface StudentExamService {

    List<ExamResponse> getCourseExams(
            Long courseId,
            String authenticatedUsername
    );
}
