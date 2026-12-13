package com.exammanagement.onlineexam.controller;

import com.exammanagement.onlineexam.dto.response.ApiErrorResponse;
import com.exammanagement.onlineexam.dto.response.ExamResponse;
import com.exammanagement.onlineexam.service.StudentExamService;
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
        path = "/api/student/courses/{courseId}/exams",
        produces = MediaType.APPLICATION_JSON_VALUE
)
@RequiredArgsConstructor
@Tag(name = "Student - Exams")
@SecurityRequirement(name = "basicAuth")
public class StudentExamController {

    private final StudentExamService studentExamService;

    @Operation(
            summary = "Get exams of my enrolled course",
            description = "List exams belonging to a course only if the authenticated student is enrolled in that course"
    )
    @ApiResponses({
            @ApiResponse(
                    responseCode = "200",
                    description = "Course exams retrieved successfully",
                    content = @Content(
                            array = @ArraySchema(
                                    schema = @Schema(
                                            implementation = ExamResponse.class
                                    )
                            )
                    )
            ),
            @ApiResponse(
                    responseCode = "400",
                    description = "Invalid course ID",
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
                    description = "Course not found or student is not enrolled",
                    content = @Content(
                            schema = @Schema(
                                    implementation = ApiErrorResponse.class
                            )
                    )
            )
    })
    @GetMapping
    public ResponseEntity<List<ExamResponse>> getCourseExams(

            @Parameter(
                    description = "ID of the enrolled course",
                    example = "5"
            )
            @PathVariable("courseId")
            @Positive(message = "Course ID must be positive")
            Long courseId,

            Authentication authentication
    ) {

        List<ExamResponse> exams =
                studentExamService.getCourseExams(
                        courseId,
                        authentication.getName()
                );

        return ResponseEntity.ok(exams);
    }
}
