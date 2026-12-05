package com.exammanagement.onlineexam.dto.response;

import io.swagger.v3.oas.annotations.media.Schema;

@Schema(description = "Question option returned to the teacher")
public record QuestionOptionResponse(

        Long id,
        String optionText,
        boolean correct

) {
}
