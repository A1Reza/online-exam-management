package com.exammanagement.onlineexam.dto.response;

import io.swagger.v3.oas.annotations.media.Schema;

import java.time.LocalDate;

@Schema(description = "Course information returned by the API")
public record CourseResponse(

        Long id,
        String title,
        LocalDate startDate,
        LocalDate endDate,
        Long teacherId

) {
}
