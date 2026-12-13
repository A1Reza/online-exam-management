package com.exammanagement.onlineexam.dto.response;

import com.exammanagement.onlineexam.entity.QuestionType;

import java.util.List;

public record StudentExamQuestionResponse(

        Long questionId,

        int questionNumber,

        String title,

        String questionText,

        QuestionType type,

        List<StudentExamQuestionOptionResponse> options

) {
}
