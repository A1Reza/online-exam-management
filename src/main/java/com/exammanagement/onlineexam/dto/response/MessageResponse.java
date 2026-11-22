package com.exammanagement.onlineexam.dto.response;

import io.swagger.v3.oas.annotations.media.Schema;

@Schema(description = "Simple API message response")
public record MessageResponse(

        String message

) {
}
