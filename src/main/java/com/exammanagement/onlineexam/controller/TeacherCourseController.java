package com.exammanagement.onlineexam.controller;

import com.exammanagement.onlineexam.dto.response.CourseResponse;
import com.exammanagement.onlineexam.service.TeacherCourseService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.ArraySchema;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@SecurityRequirement(name = "basicAuth")
@RestController
@RequestMapping(
        path = "/api/teacher/courses",
        produces = MediaType.APPLICATION_JSON_VALUE
)
@RequiredArgsConstructor
@Tag(name = "Teacher - Courses")
public class TeacherCourseController {

    private final TeacherCourseService teacherCourseService;

    @Operation(
            summary = "Get my assigned courses",
            description = "Retrieve courses assigned to the authenticated teacher"
    )
    @ApiResponses({
            @ApiResponse(
                    responseCode = "200",
                    description = "Assigned courses retrieved successfully",
                    content = @Content(
                            array = @ArraySchema(
                                    schema = @Schema(
                                            implementation = CourseResponse.class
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
            )
    })
    @GetMapping
    public ResponseEntity<List<CourseResponse>> getMyCourses(
            Authentication authentication
    ) {

        List<CourseResponse> courses =
                teacherCourseService.getAssignedCourses(
                        authentication.getName()
                );

        return ResponseEntity.ok(courses);
    }
}
