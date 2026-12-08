package com.exammanagement.onlineexam.controller;

import com.exammanagement.onlineexam.dto.request.AssignTeacherRequest;
import com.exammanagement.onlineexam.dto.request.CreateCourseRequest;
import com.exammanagement.onlineexam.dto.request.EnrollStudentRequest;
import com.exammanagement.onlineexam.dto.request.UpdateCourseRequest;
import com.exammanagement.onlineexam.dto.response.ApiErrorResponse;
import com.exammanagement.onlineexam.dto.response.CourseEnrollmentResponse;
import com.exammanagement.onlineexam.dto.response.CourseResponse;
import com.exammanagement.onlineexam.dto.response.UserResponse;
import com.exammanagement.onlineexam.service.CourseService;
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
import org.springframework.web.bind.annotation.*;

import java.util.List;

@SecurityRequirement(name = "basicAuth")
@RestController
@RequestMapping(
        path = "/api/admin/courses",
        produces = MediaType.APPLICATION_JSON_VALUE
)
@RequiredArgsConstructor
@Tag(name = "Admin - Courses")
public class AdminCourseController {

    private final CourseService courseService;

    @Operation(
            summary = "Create a new course",
            description = "Create a course without assigning a teacher"
    )
    @ApiResponses({
            @ApiResponse(
                    responseCode = "201",
                    description = "Course created successfully",
                    content = @Content(
                            schema = @Schema(
                                    implementation = CourseResponse.class
                            )
                    )
            ),
            @ApiResponse(
                    responseCode = "400",
                    description = "Invalid course data",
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
            )
    })
    @PostMapping(consumes = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<CourseResponse> createCourse(
            @Valid @RequestBody CreateCourseRequest request
    ) {

        CourseResponse response = courseService.createCourse(request);

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(response);
    }

    @Operation(
            summary = "Get all courses",
            description = "Retrieve all courses ordered by ID"
    )
    @ApiResponses({
            @ApiResponse(
                    responseCode = "200",
                    description = "Courses retrieved successfully",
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
    public ResponseEntity<List<CourseResponse>> getAllCourses() {

        return ResponseEntity.ok(
                courseService.getAllCourses()
        );
    }

    @Operation(
            summary = "Update course information",
            description = "Update course title, start date and end date"
    )
    @ApiResponses({
            @ApiResponse(
                    responseCode = "200",
                    description = "Course updated successfully",
                    content = @Content(
                            schema = @Schema(
                                    implementation = CourseResponse.class
                            )
                    )
            ),
            @ApiResponse(
                    responseCode = "400",
                    description = "Invalid course data",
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
                    description = "Course not found",
                    content = @Content(
                            schema = @Schema(
                                    implementation = ApiErrorResponse.class
                            )
                    )
            )
    })
    @PutMapping(
            path = "/{id}",
            consumes = MediaType.APPLICATION_JSON_VALUE
    )
    public ResponseEntity<CourseResponse> updateCourse(
            @Parameter(description = "Course ID", example = "1")
            @PathVariable("id") Long id,
            @Valid @RequestBody UpdateCourseRequest request
    ) {

        return ResponseEntity.ok(
                courseService.updateCourse(id, request)
        );
    }

    @Operation(
            summary = "Delete a course",
            description = "Delete an existing course by its ID"
    )
    @ApiResponses({
            @ApiResponse(
                    responseCode = "204",
                    description = "Course deleted successfully",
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
                    description = "Course not found",
                    content = @Content(
                            schema = @Schema(
                                    implementation = ApiErrorResponse.class
                            )
                    )
            ),
            @ApiResponse(
                    responseCode = "409",
                    description = "Cannot delete course because related records exist",
                    content = @Content(
                            schema = @Schema(
                                    implementation = ApiErrorResponse.class
                            )
                    )
            )
    })
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteCourse(
            @Parameter(description = "Course ID", example = "1")
            @PathVariable("id") Long id
    ) {

        courseService.deleteCourse(id);

        return ResponseEntity.noContent().build();
    }

    @Operation(
            summary = "Assign a teacher to a course",
            description = "Assign an approved teacher to a course without a teacher"
    )
    @ApiResponses({
            @ApiResponse(
                    responseCode = "200",
                    description = "Teacher assigned successfully"
            ),
            @ApiResponse(
                    responseCode = "400",
                    description = "Invalid teacher ID or role"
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
                    description = "Course or teacher not found"
            ),
            @ApiResponse(
                    responseCode = "409",
                    description = "Course already has a teacher or teacher is not approved"
            )
    })
    @PatchMapping(
            path = "/{id}/teacher",
            consumes = MediaType.APPLICATION_JSON_VALUE
    )
    public ResponseEntity<CourseResponse> assignTeacher(
            @Parameter(description = "Course ID", example = "1")
            @PathVariable("id") Long id,
            @Valid @RequestBody AssignTeacherRequest request
    ) {

        return ResponseEntity.ok(
                courseService.assignTeacher(id, request)
        );
    }

    @Operation(
            summary = "Change the teacher of a course",
            description = "Replace the current teacher with another approved teacher"
    )
    @ApiResponses({
            @ApiResponse(
                    responseCode = "200",
                    description = "Course teacher updated successfully",
                    content = @Content(
                            schema = @Schema(
                                    implementation = CourseResponse.class
                            )
                    )
            ),
            @ApiResponse(
                    responseCode = "400",
                    description = "Invalid teacher ID or role",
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
                    description = "Course or teacher not found",
                    content = @Content(
                            schema = @Schema(
                                    implementation = ApiErrorResponse.class
                            )
                    )
            ),
            @ApiResponse(
                    responseCode = "409",
                    description = "Course has no teacher or new teacher is not approved",
                    content = @Content(
                            schema = @Schema(
                                    implementation = ApiErrorResponse.class
                            )
                    )
            )
    })
    @PutMapping(
            path = "/{id}/teacher",
            consumes = MediaType.APPLICATION_JSON_VALUE
    )
    public ResponseEntity<CourseResponse> changeTeacher(
            @Parameter(description = "Course ID", example = "1")
            @PathVariable("id") Long id,
            @Valid @RequestBody AssignTeacherRequest request
    ) {

        return ResponseEntity.ok(
                courseService.changeTeacher(id, request)
        );
    }

    @Operation(
            summary = "Enroll a student in a course",
            description = "Add an approved student to a course"
    )
    @ApiResponses({
            @ApiResponse(
                    responseCode = "201",
                    description = "Student enrolled successfully",
                    content = @Content(
                            schema = @Schema(
                                    implementation = CourseEnrollmentResponse.class
                            )
                    )
            ),
            @ApiResponse(
                    responseCode = "400",
                    description = "Invalid student ID or role",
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
                    description = "Course or student not found",
                    content = @Content(
                            schema = @Schema(
                                    implementation = ApiErrorResponse.class
                            )
                    )
            ),
            @ApiResponse(
                    responseCode = "409",
                    description = "Student not approved or already enrolled",
                    content = @Content(
                            schema = @Schema(
                                    implementation = ApiErrorResponse.class
                            )
                    )
            )
    })
    @PostMapping(
            path = "/{id}/students",
            consumes = MediaType.APPLICATION_JSON_VALUE
    )
    public ResponseEntity<CourseEnrollmentResponse> enrollStudent(
            @Parameter(description = "Course ID", example = "1")
            @PathVariable("id") Long id,
            @Valid @RequestBody EnrollStudentRequest request
    ) {

        CourseEnrollmentResponse response =
                courseService.enrollStudent(id, request);

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(response);
    }

    @Operation(
            summary = "Remove a student from a course",
            description = "Remove the enrollment without deleting the student or course"
    )
    @ApiResponses({
            @ApiResponse(
                    responseCode = "204",
                    description = "Student removed successfully",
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
                    description = "Course or enrollment not found",
                    content = @Content(
                            schema = @Schema(
                                    implementation = ApiErrorResponse.class
                            )
                    )
            )
    })
    @DeleteMapping("/{courseId}/students/{studentId}")
    public ResponseEntity<Void> removeStudent(
            @Parameter(description = "Course ID", example = "1")
            @PathVariable("courseId") Long courseId,
            @Parameter(description = "Student ID", example = "2")
            @PathVariable("studentId") Long studentId
    ) {

        courseService.removeStudent(courseId, studentId);

        return ResponseEntity.noContent().build();
    }

    @Operation(
            summary = "Get students enrolled in a course",
            description = "Retrieve all students enrolled in the specified course"
    )
    @ApiResponses({
            @ApiResponse(
                    responseCode = "200",
                    description = "Course students retrieved successfully",
                    content = @Content(
                            array = @ArraySchema(
                                    schema = @Schema(
                                            implementation = UserResponse.class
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
                    description = "Course not found",
                    content = @Content(
                            schema = @Schema(
                                    implementation = ApiErrorResponse.class
                            )
                    )
            )
    })
    @GetMapping("/{courseId}/students")
    public ResponseEntity<List<UserResponse>> getCourseStudents(
            @Parameter(description = "Course ID", example = "1")
            @PathVariable("courseId") Long courseId
    ) {

        return ResponseEntity.ok(
                courseService.getCourseStudents(courseId)
        );
    }
}
