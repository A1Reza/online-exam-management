package com.exammanagement.onlineexam.dto.response;

import com.exammanagement.onlineexam.entity.Role;
import com.exammanagement.onlineexam.entity.UserStatus;
import io.swagger.v3.oas.annotations.media.Schema;

@Schema(description = "User information returned by the API")
public record UserResponse(

        Long id,
        String firstName,
        String lastName,
        String username,
        Role role,
        UserStatus status

) {
}
