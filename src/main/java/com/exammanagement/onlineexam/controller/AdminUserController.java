package com.exammanagement.onlineexam.controller;

import com.exammanagement.onlineexam.dto.request.UpdateUserRequest;
import com.exammanagement.onlineexam.dto.request.UserFilterRequest;
import com.exammanagement.onlineexam.dto.response.UserResponse;
import com.exammanagement.onlineexam.service.AdminUserService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springdoc.core.annotations.ParameterObject;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@SecurityRequirement(name = "basicAuth")
@RestController
@RequestMapping(
        path = "/api/admin/users",
        produces = MediaType.APPLICATION_JSON_VALUE
)
@RequiredArgsConstructor
@Tag(name = "Admin - Users")
public class AdminUserController {

    private final AdminUserService adminUserService;

    @Operation(
            summary = "Get and filter registered users",
            description = "Search students and teachers by role, first name and last name"
    )
    @ApiResponses({
            @ApiResponse(
                    responseCode = "200",
                    description = "Users retrieved successfully"
            ),
            @ApiResponse(
                    responseCode = "400",
                    description = "Invalid filter"
            ),
            @ApiResponse(
                    responseCode = "401",
                    description = "Authentication required"
            ),
            @ApiResponse(
                    responseCode = "403",
                    description = "Access denied"
            )
    })
    @GetMapping
    public List<UserResponse> getAllUsers(
            @Valid
            @ParameterObject
            @ModelAttribute
            UserFilterRequest filter
    ) {
        return adminUserService.getAllUsers(filter);
    }

    @Operation(
            summary = "Approve user registration",
            description = "Approve a user with PENDING status"
    )
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "User approved successfully"),
            @ApiResponse(responseCode = "403", description = "Access denied"),
            @ApiResponse(responseCode = "404", description = "User not found"),
            @ApiResponse(responseCode = "409", description = "User cannot be approved")
    })
    @PatchMapping("/{id}/approve")
    public ResponseEntity<UserResponse> approveUser(
            @Parameter(description = "User ID", example = "2")
            @PathVariable("id") Long id
    ) {
        return ResponseEntity.ok(adminUserService.approveUser(id));
    }

    @Operation(
            summary = "Reject user registration",
            description = "Reject a user with PENDING status"
    )
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "User rejected successfully"),
            @ApiResponse(responseCode = "403", description = "Access denied"),
            @ApiResponse(responseCode = "404", description = "User not found"),
            @ApiResponse(responseCode = "409", description = "User cannot be rejected")
    })
    @PatchMapping("/{id}/reject")
    public ResponseEntity<UserResponse> rejectUser(
            @Parameter(description = "User ID", example = "2")
            @PathVariable("id") Long id
    ) {
        return ResponseEntity.ok(adminUserService.rejectUser(id));
    }

    @Operation(
            summary = "Update user information and role",
            description = "Update a student's or teacher's information"
    )
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "User updated successfully"),
            @ApiResponse(responseCode = "400", description = "Invalid request or role"),
            @ApiResponse(responseCode = "403", description = "Administrator account cannot be modified"),
            @ApiResponse(responseCode = "404", description = "User not found"),
            @ApiResponse(responseCode = "409", description = "Username already exists")
    })
    @PutMapping(
            path = "/{id}",
            consumes = MediaType.APPLICATION_JSON_VALUE
    )
    public ResponseEntity<UserResponse> updateUser(
            @Parameter(description = "User ID", example = "2")
            @PathVariable("id") Long id,
            @Valid @RequestBody UpdateUserRequest request
    ) {
        return ResponseEntity.ok(
                adminUserService.updateUser(id, request)
        );
    }
}
