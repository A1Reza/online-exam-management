package com.exammanagement.onlineexam.controller;

import com.exammanagement.onlineexam.dto.request.CreateExamRequest;
import com.exammanagement.onlineexam.dto.request.UpdateExamRequest;
import com.exammanagement.onlineexam.dto.response.ApiErrorResponse;
import com.exammanagement.onlineexam.dto.response.ExamResponse;
import com.exammanagement.onlineexam.service.TeacherExamService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.ArraySchema;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;

import java.util.List;

@SecurityRequirement(name = "basicAuth")
@RestController
@RequestMapping(
        path = "/api/teacher/courses/{courseId}/exams",
        produces = MediaType.APPLICATION_JSON_VALUE
)
@RequiredArgsConstructor
@Tag(name = "Teacher - Exams")
public class TeacherExamController {

    private final TeacherExamService teacherExamService;

    @Operation(
            summary = "Create a new exam",
            description = "Create an exam for a course assigned to the authenticated teacher"
    )
    @ApiResponses({
            @ApiResponse(
                    responseCode = "201",
                    description = "Exam created successfully",
                    content = @Content(
                            schema = @Schema(
                                    implementation = ExamResponse.class
                            )
                    )
            ),
            @ApiResponse(
                    responseCode = "400",
                    description = "Invalid exam data",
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
                    description = "Course not found or not assigned to teacher",
                    content = @Content(
                            schema = @Schema(
                                    implementation = ApiErrorResponse.class
                            )
                    )
            )
    })
    @PostMapping(consumes = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<ExamResponse> createExam(
            @Parameter(description = "Course ID", example = "5")
            @PathVariable("courseId") Long courseId,

            @Valid @RequestBody CreateExamRequest request,

            Authentication authentication
    ) {

        ExamResponse response = teacherExamService.createExam(
                courseId,
                authentication.getName(),
                request
        );

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(response);
    }

    @Operation(
            summary = "Get exams created by me in a course",
            description = "List exams created by the authenticated teacher in an assigned course"
    )
    @ApiResponses({
            @ApiResponse(
                    responseCode = "200",
                    description = "Exams retrieved successfully",
                    content = @Content(
                            array = @ArraySchema(
                                    schema = @Schema(
                                            implementation = ExamResponse.class
                                    )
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
                    description = "Course not found or not assigned to teacher",
                    content = @Content(
                            schema = @Schema(
                                    implementation = ApiErrorResponse.class
                            )
                    )
            )
    })
    @GetMapping
    public ResponseEntity<List<ExamResponse>> getMyExams(
            @Parameter(description = "Course ID", example = "5")
            @PathVariable("courseId") Long courseId,

            Authentication authentication
    ) {

        List<ExamResponse> exams = teacherExamService.getCreatedExams(
                courseId,
                authentication.getName()
        );

        return ResponseEntity.ok(exams);
    }

    @Operation(
            summary = "Update an existing exam",
            description = "Update an exam created by the authenticated teacher in an assigned course"
    )
    @ApiResponses({
            @ApiResponse(
                    responseCode = "200",
                    description = "Exam updated successfully",
                    content = @Content(
                            schema = @Schema(
                                    implementation = ExamResponse.class
                            )
                    )
            ),
            @ApiResponse(
                    responseCode = "400",
                    description = "Invalid exam data",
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
                    description = "Course or exam not found, or not owned by teacher",
                    content = @Content(
                            schema = @Schema(
                                    implementation = ApiErrorResponse.class
                            )
                    )
            )
    })
    @PutMapping(
            path = "/{examId}",
            consumes = MediaType.APPLICATION_JSON_VALUE
    )
    public ResponseEntity<ExamResponse> updateExam(
            @Parameter(description = "Course ID", example = "5")
            @PathVariable("courseId") Long courseId,

            @Parameter(description = "Exam ID", example = "1")
            @PathVariable("examId") Long examId,

            @Valid @RequestBody UpdateExamRequest request,

            Authentication authentication
    ) {

        ExamResponse response = teacherExamService.updateExam(
                courseId,
                examId,
                authentication.getName(),
                request
        );

        return ResponseEntity.ok(response);
    }

    @Operation(
            summary = "Delete an exam",
            description = "Delete an exam created by the authenticated teacher in an assigned course"
    )
    @ApiResponses({
            @ApiResponse(
                    responseCode = "204",
                    description = "Exam deleted successfully",
                    content = @Content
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
                    description = "Course or exam not found, or not owned by teacher",
                    content = @Content(
                            schema = @Schema(
                                    implementation = ApiErrorResponse.class
                            )
                    )
            ),
            @ApiResponse(
                    responseCode = "409",
                    description = "Cannot delete exam while it contains assigned questions",
                    content = @Content(
                            schema = @Schema(
                                    implementation = ApiErrorResponse.class
                            )
                    )
            )
    })
    @DeleteMapping("/{examId}")
    public ResponseEntity<Void> deleteExam(
            @Parameter(description = "Course ID", example = "5")
            @PathVariable("courseId") Long courseId,

            @Parameter(description = "Exam ID", example = "1")
            @PathVariable("examId") Long examId,

            Authentication authentication
    ) {

        teacherExamService.deleteExam(
                courseId,
                examId,
                authentication.getName()
        );

        return ResponseEntity.noContent().build();
    }
}
