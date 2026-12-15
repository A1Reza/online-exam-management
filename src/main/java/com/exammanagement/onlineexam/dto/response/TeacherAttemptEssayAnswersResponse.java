package com.exammanagement.onlineexam.dto.response;

import com.exammanagement.onlineexam.entity.ExamAttemptStatus;

import io.swagger.v3.oas.annotations.media.Schema;

import java.util.List;

@Schema(description = "Essay answers of a completed exam attempt")
public record TeacherAttemptEssayAnswersResponse(

        Long examId,

        Long attemptId,

        Long studentId,

        String firstName,

        String lastName,

        String username,

        ExamAttemptStatus status,

        int essayQuestionCount,

        List<TeacherEssayAnswerResponse> answers

) {
}
