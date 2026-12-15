package com.exammanagement.onlineexam.service;

import com.exammanagement.onlineexam.entity.Exam;

public interface ExamContentProtectionService {

    Exam lockExamForStart(
            Long courseId,
            Long examId
    );

    void ensureExamEditable(Long examId);

    void ensureQuestionEditable(Long questionId);

    void ensureQuestionCanBeAssigned(
            Long examId,
            Long questionId
    );
}
