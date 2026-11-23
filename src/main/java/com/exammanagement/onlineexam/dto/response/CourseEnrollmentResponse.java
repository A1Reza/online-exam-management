package com.exammanagement.onlineexam.dto.response;

import io.swagger.v3.oas.annotations.media.Schema;

@Schema(description = "Course enrollment information")
public record CourseEnrollmentResponse(

        Long courseId,
        Long studentId

) {
}
