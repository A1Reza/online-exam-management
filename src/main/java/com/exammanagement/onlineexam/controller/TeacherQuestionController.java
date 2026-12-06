package com.exammanagement.onlineexam.controller;

import com.exammanagement.onlineexam.dto.request.CreateEssayQuestionRequest;
import com.exammanagement.onlineexam.dto.request.CreateMultipleChoiceQuestionRequest;
import com.exammanagement.onlineexam.dto.request.UpdateMultipleChoiceQuestionRequest;
import com.exammanagement.onlineexam.dto.response.ApiErrorResponse;
import com.exammanagement.onlineexam.dto.response.QuestionResponse;
import com.exammanagement.onlineexam.service.TeacherQuestionService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.ArraySchema;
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

import java.util.List;

@RestController
@RequestMapping(
        path = "/api/teacher/courses/{courseId}/questions",
        produces = MediaType.APPLICATION_JSON_VALUE
)
@RequiredArgsConstructor
@Tag(name = "Teacher - Question Bank")
@SecurityRequirement(name = "basicAuth")
public class TeacherQuestionController {

    private final TeacherQuestionService teacherQuestionService;

    @Operation(
            summary = "Create a multiple-choice question",
            description = "Create a multiple-choice question with exactly one correct option"
    )
    @ApiResponses({
            @ApiResponse(
                    responseCode = "201",
                    description = "Question created successfully",
                    content = @Content(
                            schema = @Schema(
                                    implementation = QuestionResponse.class
                            )
                    )
            ),
            @ApiResponse(
                    responseCode = "400",
                    description = "Invalid question data",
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
    @PostMapping(
            path = "/multiple-choice",
            consumes = MediaType.APPLICATION_JSON_VALUE
    )
    public ResponseEntity<QuestionResponse> createMultipleChoiceQuestion(

            @Parameter(description = "Assigned course ID", example = "5")
            @PathVariable("courseId") Long courseId,

            @Valid @RequestBody
            CreateMultipleChoiceQuestionRequest request,

            Authentication authentication
    ) {

        QuestionResponse response =
                teacherQuestionService.createMultipleChoiceQuestion(
                        courseId,
                        authentication.getName(),
                        request
                );

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(response);
    }

    @Operation(
            summary = "Create an essay question",
            description = "Create an essay question without options"
    )
    @ApiResponses({
            @ApiResponse(
                    responseCode = "201",
                    description = "Essay question created successfully",
                    content = @Content(
                            schema = @Schema(
                                    implementation = QuestionResponse.class
                            )
                    )
            ),
            @ApiResponse(
                    responseCode = "400",
                    description = "Invalid question data",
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
    @PostMapping(
            path = "/essay",
            consumes = MediaType.APPLICATION_JSON_VALUE
    )
    public ResponseEntity<QuestionResponse> createEssayQuestion(

            @Parameter(description = "Assigned course ID", example = "5")
            @PathVariable("courseId") Long courseId,

            @Valid @RequestBody CreateEssayQuestionRequest request,

            Authentication authentication
    ) {

        QuestionResponse response =
                teacherQuestionService.createEssayQuestion(
                        courseId,
                        authentication.getName(),
                        request
                );

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(response);
    }

    @Operation(
            summary = "Get questions created by me",
            description = "List my multiple-choice and essay questions in an assigned course"
    )
    @ApiResponses({
            @ApiResponse(
                    responseCode = "200",
                    description = "Questions retrieved successfully",
                    content = @Content(
                            array = @ArraySchema(
                                    schema = @Schema(
                                            implementation = QuestionResponse.class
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
    public ResponseEntity<List<QuestionResponse>> getMyQuestions(

            @Parameter(description = "Assigned course ID", example = "5")
            @PathVariable("courseId") Long courseId,

            Authentication authentication
    ) {

        List<QuestionResponse> questions =
                teacherQuestionService.getCreatedQuestions(
                        courseId,
                        authentication.getName()
                );

        return ResponseEntity.ok(questions);
    }

    @Operation(
            summary = "Update a multiple-choice question",
            description = "Update my multiple-choice question and its complete option list"
    )
    @ApiResponses({
            @ApiResponse(
                    responseCode = "200",
                    description = "Question updated successfully",
                    content = @Content(
                            schema = @Schema(
                                    implementation = QuestionResponse.class
                            )
                    )
            ),
            @ApiResponse(
                    responseCode = "400",
                    description = "Invalid question data, option IDs, or correct answers",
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
                    description = "Course or multiple-choice question not found or not owned by teacher",
                    content = @Content(
                            schema = @Schema(
                                    implementation = ApiErrorResponse.class
                            )
                    )
            )
    })
    @PutMapping(
            path = "/multiple-choice/{questionId}",
            consumes = MediaType.APPLICATION_JSON_VALUE
    )
    public ResponseEntity<QuestionResponse> updateMultipleChoiceQuestion(

            @Parameter(description = "Assigned course ID", example = "5")
            @PathVariable("courseId") Long courseId,

            @Parameter(description = "Question ID", example = "1")
            @PathVariable("questionId") Long questionId,

            @Valid @RequestBody
            UpdateMultipleChoiceQuestionRequest request,

            Authentication authentication
    ) {

        QuestionResponse response =
                teacherQuestionService.updateMultipleChoiceQuestion(
                        courseId,
                        questionId,
                        authentication.getName(),
                        request
                );

        return ResponseEntity.ok(response);
    }
}
