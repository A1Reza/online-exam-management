package com.exammanagement.onlineexam.controller;

import com.exammanagement.onlineexam.dto.response.ApiErrorResponse;
import com.exammanagement.onlineexam.dto.response.ExamAttemptStatusResponse;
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
public class StudentExamAttemptStatusController {

    private final StudentExamAttemptService studentExamAttemptService;

    @Operation(
            summary = "Get exam attempt status",
            description = "Returns the current attempt status and remaining time for the authenticated student"
    )
    @ApiResponses({

            @ApiResponse(
                    responseCode = "200",
                    description = "Attempt status retrieved successfully",
                    content = @Content(
                            schema = @Schema(
                                    implementation = ExamAttemptStatusResponse.class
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
            )
    })
    @GetMapping("/{attemptId}/status")
    public ResponseEntity<ExamAttemptStatusResponse> getAttemptStatus(

            @Parameter(
                    description = "Exam attempt ID",
                    example = "1"
            )
            @PathVariable("attemptId")
            @Positive(message = "Attempt ID must be positive")
            Long attemptId,

            Authentication authentication
    ) {

        ExamAttemptStatusResponse response =
                studentExamAttemptService.getAttemptStatus(
                        attemptId,
                        authentication.getName()
                );

        return ResponseEntity.ok(response);
    }
}
