package com.exammanagement.onlineexam.controller;

import com.exammanagement.onlineexam.dto.response.UserResponse;
import com.exammanagement.onlineexam.service.AdminUserService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping(
        path = "/api/admin/users",
        produces = MediaType.APPLICATION_JSON_VALUE
)
@RequiredArgsConstructor
@Tag(name = "Admin - Users")
public class AdminUserController {

    private final AdminUserService adminUserService;

    @Operation(summary = "Get all registered users")
    @GetMapping
    public List<UserResponse> getAllUsers() {

        return adminUserService.getAllUsers();
    }
}
