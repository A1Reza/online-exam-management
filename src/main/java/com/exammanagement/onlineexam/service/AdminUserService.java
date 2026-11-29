package com.exammanagement.onlineexam.service;

import com.exammanagement.onlineexam.dto.request.UpdateUserRequest;
import com.exammanagement.onlineexam.dto.request.UserFilterRequest;
import com.exammanagement.onlineexam.dto.response.UserResponse;

import java.util.List;

public interface AdminUserService {

    List<UserResponse> getAllUsers(UserFilterRequest filter);

    UserResponse approveUser(Long userId);

    UserResponse rejectUser(Long userId);

    UserResponse updateUser(
            Long userId,
            UpdateUserRequest request
    );

}
