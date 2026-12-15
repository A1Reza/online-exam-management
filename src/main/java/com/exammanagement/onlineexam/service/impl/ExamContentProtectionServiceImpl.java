package com.exammanagement.onlineexam.service.impl;

import com.exammanagement.onlineexam.entity.Exam;
import com.exammanagement.onlineexam.entity.Question;

import com.exammanagement.onlineexam.repository.ExamAttemptRepository;
import com.exammanagement.onlineexam.repository.ExamQuestionRepository;

import com.exammanagement.onlineexam.service.ExamContentProtectionService;

import jakarta.persistence.EntityManager;
import jakarta.persistence.LockModeType;

import lombok.RequiredArgsConstructor;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@Service
@RequiredArgsConstructor
public class ExamContentProtectionServiceImpl
        implements ExamContentProtectionService {

    private final EntityManager entityManager;
    private final ExamAttemptRepository examAttemptRepository;
    private final ExamQuestionRepository examQuestionRepository;

    @Override
    @Transactional(propagation = Propagation.MANDATORY)
    public Exam lockExamForStart(
            Long courseId,
            Long examId
    ) {

        Exam exam = lockExam(examId);

        if (!exam.getCourse().getId().equals(courseId)) {
            throw new ResponseStatusException(
                    HttpStatus.NOT_FOUND,
                    "Exam not found in this course"
            );
        }

        return exam;
    }

    @Override
    @Transactional(propagation = Propagation.MANDATORY)
    public void ensureExamEditable(Long examId) {

        lockExam(examId);

        if (examAttemptRepository.existsByExam_Id(examId)) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Exam cannot be modified after a student has started it"
            );
        }
    }

    @Override
    @Transactional(propagation = Propagation.MANDATORY)
    public void ensureQuestionEditable(Long questionId) {

        lockQuestion(questionId);

        List<Long> examIds = examQuestionRepository
                .findExamIdsByQuestionId(questionId);

        for (Long examId : examIds) {
            ensureExamEditable(examId);
        }
    }

    @Override
    @Transactional(propagation = Propagation.MANDATORY)
    public void ensureQuestionCanBeAssigned(
            Long examId,
            Long questionId
    ) {

        // Keep assignment and question edits synchronized.
        lockQuestion(questionId);

        // No assignment changes after the first attempt.
        ensureExamEditable(examId);
    }

    private Exam lockExam(Long examId) {

        Exam exam = entityManager.find(
                Exam.class,
                examId,
                LockModeType.PESSIMISTIC_WRITE
        );

        if (exam == null) {
            throw new ResponseStatusException(
                    HttpStatus.NOT_FOUND,
                    "Exam not found"
            );
        }

        return exam;
    }

    private Question lockQuestion(Long questionId) {

        Question question = entityManager.find(
                Question.class,
                questionId,
                LockModeType.PESSIMISTIC_WRITE
        );

        if (question == null) {
            throw new ResponseStatusException(
                    HttpStatus.NOT_FOUND,
                    "Question not found"
            );
        }

        return question;
    }
}
