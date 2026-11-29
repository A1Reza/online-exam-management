package com.exammanagement.onlineexam.dto.response;

import io.swagger.v3.oas.annotations.media.Schema;

@Schema(description = "Exam information returned by the API")
public record ExamResponse(

        Long id,
        String title,
        String description,
        Integer durationMinutes,
        Long courseId,
        Long createdByTeacherId

) {
}
