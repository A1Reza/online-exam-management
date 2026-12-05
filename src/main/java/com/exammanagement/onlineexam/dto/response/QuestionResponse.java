package com.exammanagement.onlineexam.dto.response;

import com.exammanagement.onlineexam.entity.QuestionType;
import io.swagger.v3.oas.annotations.media.Schema;

import java.util.List;

@Schema(description = "Question information returned to the teacher")
public record QuestionResponse(

        Long id,
        String title,
        String questionText,
        QuestionType type,
        Long courseId,
        Long createdByTeacherId,
        List<QuestionOptionResponse> options

) {
}
