package com.exammanagement.onlineexam.mapper;

import com.exammanagement.onlineexam.dto.request.RegisterUserRequest;
import com.exammanagement.onlineexam.dto.request.UpdateUserRequest;
import com.exammanagement.onlineexam.dto.response.UserResponse;
import com.exammanagement.onlineexam.entity.User;
import com.exammanagement.onlineexam.entity.UserStatus;
import org.springframework.stereotype.Component;

@Component
public class UserMapper {

    public User toEntity(
            RegisterUserRequest request,
            String encodedPassword
    ) {

        User user = new User();

        user.setFirstName(request.firstName());
        user.setLastName(request.lastName());
        user.setUsername(request.username());
        user.setPasswordHash(encodedPassword);
        user.setRole(request.role());
        user.setStatus(UserStatus.PENDING);

        return user;
    }

    public UserResponse toResponse(User user) {

        return new UserResponse(
                user.getId(),
                user.getFirstName(),
                user.getLastName(),
                user.getUsername(),
                user.getRole(),
                user.getStatus()
        );
    }

    public void updateEntity(
            UpdateUserRequest request,
            User user
    ) {

        user.setFirstName(request.firstName());
        user.setLastName(request.lastName());
        user.setUsername(request.username());
        user.setRole(request.role());
    }
}
