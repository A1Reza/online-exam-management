package com.exammanagement.onlineexam.controller;

import com.exammanagement.onlineexam.dto.response.ApiErrorResponse;
import com.exammanagement.onlineexam.dto.response.StudentExamQuestionsResponse;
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

import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping(
        path = "/api/student/attempts",
        produces = MediaType.APPLICATION_JSON_VALUE
)
@RequiredArgsConstructor
@Tag(name = "Student - Exam Attempts")
@SecurityRequirement(name = "basicAuth")
public class StudentExamAttemptQuestionsController {

    private final StudentExamAttemptService studentExamAttemptService;

    @Operation(
            summary = "Get exam attempt questions",
            description = "Returns ordered questions and their options for the authenticated student's active exam attempt. Correct answers are never exposed."
    )
    @ApiResponses({

            @ApiResponse(
                    responseCode = "200",
                    description = "Questions retrieved successfully",
                    content = @Content(
                            schema = @Schema(
                                    implementation = StudentExamQuestionsResponse.class
                            )
                    )
            ),

            @ApiResponse(
                    responseCode = "400",
                    description = "Invalid attempt ID",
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
                    description = "Attempt not found",
                    content = @Content(
                            schema = @Schema(
                                    implementation = ApiErrorResponse.class
                            )
                    )
            ),

            @ApiResponse(
                    responseCode = "409",
                    description = "Attempt is expired or not active",
                    content = @Content(
                            schema = @Schema(
                                    implementation = ApiErrorResponse.class
                            )
                    )
            )
    })
    @GetMapping("/{attemptId}/questions")
    public ResponseEntity<StudentExamQuestionsResponse> getAttemptQuestions(

            @Parameter(
                    description = "Exam attempt ID",
                    example = "1"
            )
            @PathVariable("attemptId")
            @Positive(message = "Attempt ID must be positive")
            Long attemptId,

            Authentication authentication
    ) {

        StudentExamQuestionsResponse response =
                studentExamAttemptService.getAttemptQuestions(
                        attemptId,
                        authentication.getName()
                );

        return ResponseEntity.ok(response);
    }
}
