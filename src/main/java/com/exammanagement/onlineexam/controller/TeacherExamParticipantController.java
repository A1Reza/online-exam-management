package com.exammanagement.onlineexam.controller;

import com.exammanagement.onlineexam.dto.response.TeacherExamParticipantsResponse;
import com.exammanagement.onlineexam.service.TeacherExamParticipantService;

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
public class TeacherExamParticipantController {

    private final TeacherExamParticipantService teacherExamParticipantService;

    @Operation(
            summary = "View exam participants",
            description = "Returns student names, participant count and attempt statuses for an exam owned by the authenticated teacher. Scores are not calculated in this step."
    )
    @ApiResponses({

            @ApiResponse(
                    responseCode = "200",
                    description = "Participants retrieved successfully",
                    content = @Content(
                            schema = @Schema(
                                    implementation = TeacherExamParticipantsResponse.class
                            )
                    )
            ),

            @ApiResponse(
                    responseCode = "400",
                    description = "Invalid course or exam ID"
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
                    description = "Course or exam not found or not owned by teacher"
            )
    })
    @GetMapping("/participants")
    public ResponseEntity<TeacherExamParticipantsResponse> getParticipants(

            @Parameter(description = "Course ID")
            @PathVariable("courseId")
            @Positive(message = "Course ID must be positive")
            Long courseId,

            @Parameter(description = "Exam ID")
            @PathVariable("examId")
            @Positive(message = "Exam ID must be positive")
            Long examId,

            Authentication authentication
    ) {

        TeacherExamParticipantsResponse response =
                teacherExamParticipantService.getParticipants(
                        courseId,
                        examId,
                        authentication.getName()
                );

        return ResponseEntity.ok(response);
    }
}
