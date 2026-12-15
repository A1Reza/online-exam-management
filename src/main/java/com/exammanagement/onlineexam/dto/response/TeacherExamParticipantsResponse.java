package com.exammanagement.onlineexam.dto.response;

import io.swagger.v3.oas.annotations.media.Schema;

import java.util.List;

@Schema(description = "Exam participants summary")
public record TeacherExamParticipantsResponse(

        Long examId,
        long participantCount,
        long completedCount,
        List<TeacherExamParticipantResponse> participants

) {
}
