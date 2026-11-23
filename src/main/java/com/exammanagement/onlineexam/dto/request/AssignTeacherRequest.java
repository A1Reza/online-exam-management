package com.exammanagement.onlineexam.dto.request;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

@Schema(description = "Request for assigning a teacher to a course")
public record AssignTeacherRequest(

        @Schema(
                description = "ID of the teacher",
                example = "3"
        )
        @NotNull(message = "Teacher ID is required")
        @Positive(message = "Teacher ID must be a positive number")
        Long teacherId

) {
}
