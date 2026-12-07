package com.exammanagement.onlineexam.controller;

import com.exammanagement.onlineexam.dto.request.AddExamQuestionRequest;
import com.exammanagement.onlineexam.dto.request.UpdateExamQuestionPointsRequest;
import com.exammanagement.onlineexam.dto.response.ApiErrorResponse;
import com.exammanagement.onlineexam.dto.response.ExamQuestionResponse;
import com.exammanagement.onlineexam.dto.response.ExamQuestionsResponse;
import com.exammanagement.onlineexam.service.TeacherExamQuestionService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping(
        path = "/api/teacher/courses/{courseId}/exams/{examId}/questions",
        produces = MediaType.APPLICATION_JSON_VALUE
)
@RequiredArgsConstructor
@Tag(name = "Teacher - Exam Questions")
@SecurityRequirement(name = "basicAuth")
public class TeacherExamQuestionController {

    private final TeacherExamQuestionService teacherExamQuestionService;

    @Operation(
            summary = "Add a question to an exam",
            description = "Attach a question from the teacher question bank to an exam in the same assigned course"
    )
    @ApiResponses({
            @ApiResponse(
                    responseCode = "201",
                    description = "Question added successfully",
                    content = @Content(
                            schema = @Schema(
                                    implementation = ExamQuestionResponse.class
                            )
                    )
            ),
            @ApiResponse(
                    responseCode = "400",
                    description = "Invalid question ID or points",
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
                    description = "Course, exam or question not found or not owned",
                    content = @Content(
                            schema = @Schema(
                                    implementation = ApiErrorResponse.class
                            )
                    )
            ),
            @ApiResponse(
                    responseCode = "409",
                    description = "Question already added to this exam",
                    content = @Content(
                            schema = @Schema(
                                    implementation = ApiErrorResponse.class
                            )
                    )
            )
    })
    @PostMapping(
            consumes = MediaType.APPLICATION_JSON_VALUE
    )
    public ResponseEntity<ExamQuestionResponse> addQuestionToExam(
            @Parameter(description = "Assigned course ID", example = "5")
            @PathVariable("courseId") Long courseId,

            @Parameter(description = "Exam ID", example = "10")
            @PathVariable("examId") Long examId,

            @Valid @RequestBody AddExamQuestionRequest request,

            Authentication authentication
    ) {

        ExamQuestionResponse response =
                teacherExamQuestionService.addQuestionToExam(
                        courseId,
                        examId,
                        authentication.getName(),
                        request
                );

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(response);
    }

    @Operation(
            summary = "Get questions assigned to an exam",
            description = "List exam questions with their points and calculate total exam points"
    )
    @ApiResponses({
            @ApiResponse(
                    responseCode = "200",
                    description = "Exam questions retrieved successfully",
                    content = @Content(
                            schema = @Schema(
                                    implementation = ExamQuestionsResponse.class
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
                    description = "Course or exam not found or not owned by teacher",
                    content = @Content(
                            schema = @Schema(
                                    implementation = ApiErrorResponse.class
                            )
                    )
            )
    })
    @GetMapping
    public ResponseEntity<ExamQuestionsResponse> getExamQuestions(
            @Parameter(description = "Assigned course ID", example = "5")
            @PathVariable("courseId") Long courseId,

            @Parameter(description = "Exam ID", example = "10")
            @PathVariable("examId") Long examId,

            Authentication authentication
    ) {

        ExamQuestionsResponse response =
                teacherExamQuestionService.getExamQuestions(
                        courseId,
                        examId,
                        authentication.getName()
                );

        return ResponseEntity.ok(response);
    }

    @Operation(
            summary = "Update points of a question in an exam",
            description = "Update the points of one exam-question association"
    )
    @ApiResponses({
            @ApiResponse(
                    responseCode = "200",
                    description = "Question points updated successfully",
                    content = @Content(
                            schema = @Schema(
                                    implementation = ExamQuestionResponse.class
                            )
                    )
            ),
            @ApiResponse(
                    responseCode = "400",
                    description = "Invalid points",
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
                    description = "Course, exam or question assignment not found or not owned",
                    content = @Content(
                            schema = @Schema(
                                    implementation = ApiErrorResponse.class
                            )
                    )
            )
    })
    @PutMapping(
            path = "/{examQuestionId}",
            consumes = MediaType.APPLICATION_JSON_VALUE
    )
    public ResponseEntity<ExamQuestionResponse> updateExamQuestionPoints(
            @Parameter(description = "Assigned course ID", example = "5")
            @PathVariable("courseId") Long courseId,

            @Parameter(description = "Exam ID", example = "10")
            @PathVariable("examId") Long examId,

            @Parameter(
                    description = "ExamQuestion association ID",
                    example = "21"
            )
            @PathVariable("examQuestionId") Long examQuestionId,

            @Valid @RequestBody UpdateExamQuestionPointsRequest request,

            Authentication authentication
    ) {

        ExamQuestionResponse response =
                teacherExamQuestionService.updateExamQuestionPoints(
                        courseId,
                        examId,
                        examQuestionId,
                        authentication.getName(),
                        request
                );

        return ResponseEntity.ok(response);
    }

    @Operation(
            summary = "Remove a question from an exam",
            description = "Delete only the exam-question association; the question and its options remain in the question bank"
    )
    @ApiResponses({
            @ApiResponse(
                    responseCode = "204",
                    description = "Question removed from exam",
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
                    description = "Course, exam or question assignment not found or not owned",
                    content = @Content(
                            schema = @Schema(
                                    implementation = ApiErrorResponse.class
                            )
                    )
            )
    })
    @DeleteMapping("/{examQuestionId}")
    public ResponseEntity<Void> removeQuestionFromExam(
            @Parameter(description = "Assigned course ID", example = "5")
            @PathVariable("courseId") Long courseId,

            @Parameter(description = "Exam ID", example = "10")
            @PathVariable("examId") Long examId,

            @Parameter(
                    description = "ExamQuestion association ID",
                    example = "21"
            )
            @PathVariable("examQuestionId") Long examQuestionId,

            Authentication authentication
    ) {

        teacherExamQuestionService.removeQuestionFromExam(
                courseId,
                examId,
                examQuestionId,
                authentication.getName()
        );

        return ResponseEntity.noContent().build();
    }
}
