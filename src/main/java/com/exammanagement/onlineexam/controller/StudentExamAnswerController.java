package com.exammanagement.onlineexam.controller;

import com.exammanagement.onlineexam.dto.request.SaveExamAnswerRequest;
import com.exammanagement.onlineexam.dto.response.ApiErrorResponse;
import com.exammanagement.onlineexam.dto.response.ExamAnswerResponse;
import com.exammanagement.onlineexam.service.StudentExamAttemptService;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;

import jakarta.validation.Valid;
import jakarta.validation.constraints.Positive;

import lombok.RequiredArgsConstructor;

import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping(
        path = "/api/student/attempts/{attemptId}/questions/{questionId}/answer",
        produces = MediaType.APPLICATION_JSON_VALUE
)
@RequiredArgsConstructor
@Tag(name = "Student - Exam Answers")
@SecurityRequirement(name = "basicAuth")
public class StudentExamAnswerController {

    private final StudentExamAttemptService studentExamAttemptService;

    @Operation(
            summary = "Save or update an exam answer",
            description = "Save a multiple-choice selection or essay answer for the authenticated student's active attempt. The answer can be updated until the attempt expires or is submitted."
    )
    @ApiResponses({

            @ApiResponse(
                    responseCode = "200",
                    description = "Answer saved successfully",
                    content = @Content(
                            schema = @Schema(
                                    implementation = ExamAnswerResponse.class
                            )
                    )
            ),

            @ApiResponse(
                    responseCode = "400",
                    description = "Invalid answer, selected option or identifier",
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
                    description = "Attempt or question not found or not owned",
                    content = @Content(
                            schema = @Schema(
                                    implementation = ApiErrorResponse.class
                            )
                    )
            ),

            @ApiResponse(
                    responseCode = "409",
                    description = "Attempt is expired, submitted or otherwise not active",
                    content = @Content(
                            schema = @Schema(
                                    implementation = ApiErrorResponse.class
                            )
                    )
            )
    })
    @PutMapping(
            consumes = MediaType.APPLICATION_JSON_VALUE
    )
    public ResponseEntity<ExamAnswerResponse> saveAnswer(

            @Parameter(
                    description = "Student exam attempt ID",
                    example = "5"
            )
            @PathVariable("attemptId")
            @Positive(message = "Attempt ID must be positive")
            Long attemptId,

            @Parameter(
                    description = "Question ID from the attempt questions response",
                    example = "15"
            )
            @PathVariable("questionId")
            @Positive(message = "Question ID must be positive")
            Long questionId,

            @Valid @RequestBody SaveExamAnswerRequest request,

            Authentication authentication
    ) {

        ExamAnswerResponse response =
                studentExamAttemptService.saveAnswer(
                        attemptId,
                        questionId,
                        authentication.getName(),
                        request
                );

        return ResponseEntity.ok(response);
    }
}
