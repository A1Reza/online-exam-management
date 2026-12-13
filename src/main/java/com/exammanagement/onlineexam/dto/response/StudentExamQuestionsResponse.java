package com.exammanagement.onlineexam.dto.response;

import com.exammanagement.onlineexam.entity.ExamAttemptStatus;

import java.util.List;

public record StudentExamQuestionsResponse(

        Long attemptId,

        ExamAttemptStatus status,

        List<StudentExamQuestionResponse> questions

) {
}
