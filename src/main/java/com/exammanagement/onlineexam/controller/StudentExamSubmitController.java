package com.exammanagement.onlineexam.controller;

import com.exammanagement.onlineexam.dto.response.ApiErrorResponse;
import com.exammanagement.onlineexam.dto.response.SubmitExamResponse;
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
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping(
        path = "/api/student/attempts",
        produces = MediaType.APPLICATION_JSON_VALUE
)
@RequiredArgsConstructor
@Tag(name = "Student - Exam Attempts")
@SecurityRequirement(name = "basicAuth")
public class StudentExamSubmitController {

    private final StudentExamAttemptService studentExamAttemptService;

    @Operation(
            summary = "Submit an exam attempt",
            description = "Finalize the authenticated student's active attempt. Submission is allowed before expiration, including with unanswered questions. Further answer changes are rejected."
    )
    @ApiResponses({

            @ApiResponse(
                    responseCode = "200",
                    description = "Exam submitted successfully",
                    content = @Content(
                            schema = @Schema(
                                    implementation = SubmitExamResponse.class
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
                    description = "Attempt not found or not owned by student",
                    content = @Content(
                            schema = @Schema(
                                    implementation = ApiErrorResponse.class
                            )
                    )
            ),

            @ApiResponse(
                    responseCode = "409",
                    description = "Attempt already submitted or expired",
                    content = @Content(
                            schema = @Schema(
                                    implementation = ApiErrorResponse.class
                            )
                    )
            )
    })
    @PostMapping("/{attemptId}/submit")
    public ResponseEntity<SubmitExamResponse> submitExam(

            @Parameter(
                    description = "ID of the exam attempt",
                    example = "5"
            )
            @PathVariable("attemptId")
            @Positive(message = "Attempt ID must be positive")
            Long attemptId,

            Authentication authentication
    ) {

        SubmitExamResponse response =
                studentExamAttemptService.submitExam(
                        attemptId,
                        authentication.getName()
                );

        return ResponseEntity.ok(response);
    }
}
