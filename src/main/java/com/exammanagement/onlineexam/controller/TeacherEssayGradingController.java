package com.exammanagement.onlineexam.controller;

import com.exammanagement.onlineexam.dto.request.GradeEssayAnswerRequest;
import com.exammanagement.onlineexam.dto.response.TeacherEssayAnswerResponse;

import com.exammanagement.onlineexam.service.TeacherEssayGradingService;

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
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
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
public class TeacherEssayGradingController {

    private final TeacherEssayGradingService teacherEssayGradingService;

    @Operation(
            summary = "Grade an essay answer",
            description = """
                    Allows the exam's teacher to assign or update
                    the points of an essay answer in a completed
                    exam attempt.

                    Awarded points must be between zero and
                    the maximum points assigned to the question.

                    An unanswered essay can only receive zero.
                    """
    )
    @ApiResponses({

            @ApiResponse(
                    responseCode = "200",
                    description = "Essay grade saved successfully",
                    content = @Content(
                            schema = @Schema(
                                    implementation =
                                            TeacherEssayAnswerResponse.class
                            )
                    )
            ),

            @ApiResponse(
                    responseCode = "400",
                    description = "Invalid ID or awarded points"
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
                    description = "Course, exam, attempt or question not found"
            ),

            @ApiResponse(
                    responseCode = "409",
                    description = "Attempt is active or question is not an essay"
            )
    })
    @PutMapping(
            path = "/attempts/{attemptId}/essay-answers/{examQuestionId}/grade",
            consumes = MediaType.APPLICATION_JSON_VALUE
    )
    public ResponseEntity<TeacherEssayAnswerResponse> gradeEssayAnswer(

            @Parameter(description = "Course ID")
            @PathVariable("courseId")
            @Positive
            Long courseId,

            @Parameter(description = "Exam ID")
            @PathVariable("examId")
            @Positive
            Long examId,

            @Parameter(description = "Attempt ID")
            @PathVariable("attemptId")
            @Positive
            Long attemptId,

            @Parameter(description = "Exam question assignment ID")
            @PathVariable("examQuestionId")
            @Positive
            Long examQuestionId,

            @Valid
            @RequestBody
            GradeEssayAnswerRequest request,

            Authentication authentication
    ) {

        TeacherEssayAnswerResponse response =
                teacherEssayGradingService.gradeEssayAnswer(
                        courseId,
                        examId,
                        attemptId,
                        examQuestionId,
                        authentication.getName(),
                        request
                );

        return ResponseEntity.ok(response);
    }
}
