package com.exammanagement.onlineexam.service;

import com.exammanagement.onlineexam.dto.response.TeacherExamParticipantsResponse;

public interface TeacherExamParticipantService {

    TeacherExamParticipantsResponse getParticipants(
            Long courseId,
            Long examId,
            String authenticatedUsername
    );
}
