package com.exammanagement.onlineexam.service;

import com.exammanagement.onlineexam.dto.request.RegisterUserRequest;
import com.exammanagement.onlineexam.dto.response.UserResponse;

public interface UserRegistrationService {

    UserResponse register(RegisterUserRequest request);

}
