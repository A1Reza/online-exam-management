package com.exammanagement.onlineexam.controller;

import com.exammanagement.onlineexam.dto.response.TeacherAttemptEssayAnswersResponse;
import com.exammanagement.onlineexam.service.TeacherEssayAnswerService;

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
        path = "/api/teacher/courses/{courseId}/exams/{examId}",
        produces = MediaType.APPLICATION_JSON_VALUE
)
@RequiredArgsConstructor
@Tag(name = "Teacher - Exam Grading")
@SecurityRequirement(name = "basicAuth")
public class TeacherEssayAnswerController {

    private final TeacherEssayAnswerService teacherEssayAnswerService;

    @Operation(
            summary = "View a student's essay answers",
            description = """
                    Returns essay questions and saved essay answers
                    for a completed exam attempt.
                    Only the teacher who owns the course and created
                    the exam can access this endpoint.
                    No grades can be changed through this endpoint.
                    """
    )
    @ApiResponses({

            @ApiResponse(
                    responseCode = "200",
                    description = "Essay answers retrieved successfully",
                    content = @Content(
                            schema = @Schema(
                                    implementation =
                                            TeacherAttemptEssayAnswersResponse.class
                            )
                    )
            ),

            @ApiResponse(
                    responseCode = "400",
                    description = "Invalid course, exam or attempt ID"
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
                    description = "Course, exam or attempt not found"
            ),

            @ApiResponse(
                    responseCode = "409",
                    description = "Exam attempt is not completed"
            )
    })
    @GetMapping("/attempts/{attemptId}/essay-answers")
    public ResponseEntity<TeacherAttemptEssayAnswersResponse> getEssayAnswers(

            @Parameter(description = "Course ID")
            @PathVariable("courseId")
            @Positive(message = "Course ID must be positive")
            Long courseId,

            @Parameter(description = "Exam ID")
            @PathVariable("examId")
            @Positive(message = "Exam ID must be positive")
            Long examId,

            @Parameter(description = "Exam attempt ID")
            @PathVariable("attemptId")
            @Positive(message = "Attempt ID must be positive")
            Long attemptId,

            Authentication authentication
    ) {

        TeacherAttemptEssayAnswersResponse response =
                teacherEssayAnswerService.getEssayAnswers(
                        courseId,
                        examId,
                        attemptId,
                        authentication.getName()
                );

        return ResponseEntity.ok(response);
    }
}
