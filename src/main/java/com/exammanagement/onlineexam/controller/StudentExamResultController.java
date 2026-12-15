package com.exammanagement.onlineexam.controller;

import com.exammanagement.onlineexam.dto.response.StudentExamResultResponse;
import com.exammanagement.onlineexam.service.StudentExamResultService;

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
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping(
        path = "/api/student/attempts",
        produces = MediaType.APPLICATION_JSON_VALUE
)
@RequiredArgsConstructor
@Tag(name = "Student - Exam Results")
@SecurityRequirement(name = "basicAuth")
public class StudentExamResultController {

    private final StudentExamResultService studentExamResultService;

    @Operation(
            summary = "View final exam result",
            description = """
                    Returns the final score, maximum score and
                    percentage for an exam attempt owned by the
                    authenticated student.

                    The attempt must be submitted or expired,
                    and all exam questions must be graded.

                    Correct answers are not exposed.
                    """
    )
    @ApiResponses({

            @ApiResponse(
                    responseCode = "200",
                    description = "Final exam result retrieved",
                    content = @Content(
                            schema = @Schema(
                                    implementation =
                                            StudentExamResultResponse.class
                            )
                    )
            ),

            @ApiResponse(
                    responseCode = "400",
                    description = "Invalid attempt ID"
            ),

            @ApiResponse(
                    responseCode = "401",
                    description = "Authentication required"
            ),

            @ApiResponse(
                    responseCode = "403",
                    description = "Access denied"
            ),

            @ApiResponse(
                    responseCode = "404",
                    description = "Attempt not found or not owned by student"
            ),

            @ApiResponse(
                    responseCode = "409",
                    description = "Exam is active, grading is incomplete, or grade data is inconsistent"
            )
    })
    @GetMapping("/{attemptId}/result")
    public ResponseEntity<StudentExamResultResponse> getFinalResult(

            @Parameter(description = "Exam attempt ID")
            @PathVariable("attemptId")
            @Positive(message = "Attempt ID must be positive")
            Long attemptId,

            Authentication authentication
    ) {

        StudentExamResultResponse response =
                studentExamResultService.getFinalResult(
                        attemptId,
                        authentication.getName()
                );

        return ResponseEntity.ok(response);
    }
}
