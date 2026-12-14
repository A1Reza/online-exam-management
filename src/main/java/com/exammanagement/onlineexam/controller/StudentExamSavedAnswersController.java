package com.exammanagement.onlineexam.controller;

import com.exammanagement.onlineexam.dto.response.ApiErrorResponse;
import com.exammanagement.onlineexam.dto.response.ExamAnswerResponse;
import com.exammanagement.onlineexam.service.StudentExamAttemptService;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.ArraySchema;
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
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping(
        path = "/api/student/attempts",
        produces = MediaType.APPLICATION_JSON_VALUE
)
@RequiredArgsConstructor
@Tag(name = "Student - Exam Answers")
@SecurityRequirement(name = "basicAuth")
public class StudentExamSavedAnswersController {

    private final StudentExamAttemptService studentExamAttemptService;

    @Operation(
            summary = "Get saved exam answers",
            description = "Recover previously saved multiple-choice and essay answers for the authenticated student's active attempt. The attempt must not be submitted or expired."
    )
    @ApiResponses({

            @ApiResponse(
                    responseCode = "200",
                    description = "Saved answers retrieved successfully",
                    content = @Content(
                            array = @ArraySchema(
                                    schema = @Schema(
                                            implementation = ExamAnswerResponse.class
                                    )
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
                    description = "Attempt not found or does not belong to student",
                    content = @Content(
                            schema = @Schema(
                                    implementation = ApiErrorResponse.class
                            )
                    )
            ),

            @ApiResponse(
                    responseCode = "409",
                    description = "Attempt is expired or already submitted",
                    content = @Content(
                            schema = @Schema(
                                    implementation = ApiErrorResponse.class
                            )
                    )
            )
    })
    @GetMapping("/{attemptId}/answers")
    public ResponseEntity<List<ExamAnswerResponse>> getSavedAnswers(

            @Parameter(
                    description = "Exam attempt ID",
                    example = "5"
            )
            @PathVariable("attemptId")
            @Positive(message = "Attempt ID must be positive")
            Long attemptId,

            Authentication authentication
    ) {

        List<ExamAnswerResponse> answers =
                studentExamAttemptService.getSavedAnswers(
                        attemptId,
                        authentication.getName()
                );

        return ResponseEntity.ok(answers);
    }
}
