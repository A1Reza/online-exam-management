package com.exammanagement.onlineexam.service;

import com.exammanagement.onlineexam.dto.request.SaveExamAnswerRequest;

import com.exammanagement.onlineexam.dto.response.ExamAnswerResponse;
import com.exammanagement.onlineexam.dto.response.ExamAttemptResponse;
import com.exammanagement.onlineexam.dto.response.ExamAttemptStatusResponse;
import com.exammanagement.onlineexam.dto.response.StudentExamQuestionsResponse;
import com.exammanagement.onlineexam.dto.response.SubmitExamResponse;

import java.util.List;

public interface StudentExamAttemptService {

    ExamAttemptResponse startExam(
            Long courseId,
            Long examId,
            String authenticatedUsername
    );

    ExamAttemptStatusResponse getAttemptStatus(
            Long attemptId,
            String authenticatedUsername
    );

    StudentExamQuestionsResponse getAttemptQuestions(
            Long attemptId,
            String authenticatedUsername
    );

    ExamAnswerResponse saveAnswer(
            Long attemptId,
            Long questionId,
            String authenticatedUsername,
            SaveExamAnswerRequest request
    );

    List<ExamAnswerResponse> getSavedAnswers(
            Long attemptId,
            String authenticatedUsername
    );

    SubmitExamResponse submitExam(
            Long attemptId,
            String authenticatedUsername
    );
}
