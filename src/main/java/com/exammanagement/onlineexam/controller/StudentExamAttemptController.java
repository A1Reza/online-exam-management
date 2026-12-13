package com.exammanagement.onlineexam.controller;

import com.exammanagement.onlineexam.dto.response.ApiErrorResponse;
import com.exammanagement.onlineexam.dto.response.ExamAttemptResponse;
import com.exammanagement.onlineexam.service.StudentExamAttemptService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.constraints.Positive;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping(
        path = "/api/student/courses/{courseId}/exams/{examId}/attempts",
        produces = MediaType.APPLICATION_JSON_VALUE
)
@RequiredArgsConstructor
@Tag(name = "Student - Exam Attempts")
@SecurityRequirement(name = "basicAuth")
public class StudentExamAttemptController {

    private final StudentExamAttemptService studentExamAttemptService;

    @Operation(
            summary = "Start an exam",
            description = "Create one exam attempt for the authenticated student. The student must be enrolled, the exam must contain questions, and no previous attempt may exist."
    )
    @ApiResponses({
            @ApiResponse(
                    responseCode = "201",
                    description = "Exam started successfully",
                    content = @Content(
                            schema = @Schema(
                                    implementation = ExamAttemptResponse.class
                            )
                    )
            ),
            @ApiResponse(
                    responseCode = "400",
                    description = "Invalid course or exam ID",
                    content = @Content(
                            schema = @Schema(
                                    implementation = ApiErrorResponse.class
                            )
                    )
            ),
            @ApiResponse(
                    responseCode = "401",
                    description = "Authentication required",
                    content = @Content
            ),
            @ApiResponse(
                    responseCode = "403",
                    description = "Access denied",
                    content = @Content
            ),
            @ApiResponse(
                    responseCode = "404",
                    description = "Course not enrolled or exam not found in course",
                    content = @Content(
                            schema = @Schema(
                                    implementation = ApiErrorResponse.class
                            )
                    )
            ),
            @ApiResponse(
                    responseCode = "409",
                    description = "Exam has no questions, invalid duration, or student already attempted it",
                    content = @Content(
                            schema = @Schema(
                                    implementation = ApiErrorResponse.class
                            )
                    )
            )
    })
    @PostMapping
    public ResponseEntity<ExamAttemptResponse> startExam(

            @Parameter(
                    description = "Enrolled course ID",
                    example = "5"
            )
            @PathVariable("courseId")
            @Positive(message = "Course ID must be positive")
            Long courseId,

            @Parameter(
                    description = "Exam ID",
                    example = "10"
            )
            @PathVariable("examId")
            @Positive(message = "Exam ID must be positive")
            Long examId,

            Authentication authentication
    ) {

        ExamAttemptResponse response =
                studentExamAttemptService.startExam(
                        courseId,
                        examId,
                        authentication.getName()
                );

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(response);
    }
}
