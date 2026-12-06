package com.exammanagement.onlineexam.service.impl;

import com.exammanagement.onlineexam.dto.request.AddExamQuestionRequest;
import com.exammanagement.onlineexam.dto.response.ExamQuestionResponse;
import com.exammanagement.onlineexam.entity.Exam;
import com.exammanagement.onlineexam.entity.ExamQuestion;
import com.exammanagement.onlineexam.entity.Question;
import com.exammanagement.onlineexam.mapper.ExamQuestionMapper;
import com.exammanagement.onlineexam.repository.CourseRepository;
import com.exammanagement.onlineexam.repository.ExamQuestionRepository;
import com.exammanagement.onlineexam.repository.ExamRepository;
import com.exammanagement.onlineexam.repository.QuestionRepository;
import com.exammanagement.onlineexam.service.TeacherExamQuestionService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

@Service
@RequiredArgsConstructor
public class TeacherExamQuestionServiceImpl
        implements TeacherExamQuestionService {

    private final CourseRepository courseRepository;
    private final ExamRepository examRepository;
    private final QuestionRepository questionRepository;
    private final ExamQuestionRepository examQuestionRepository;

    private final ExamQuestionMapper examQuestionMapper;

    @Override
    @Transactional
    public ExamQuestionResponse addQuestionToExam(
            Long courseId,
            Long examId,
            String authenticatedUsername,
            AddExamQuestionRequest request
    ) {

        //Verify the teacher currently owns the course.
        courseRepository
                .findByIdAndTeacher_Username(
                        courseId,
                        authenticatedUsername
                )
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Course not found or not assigned to you"
                ));

        //Verify exam belongs to this course and teacher.
        Exam exam = examRepository
                .findByIdAndCourse_IdAndCreatedByTeacher_Username(
                        examId,
                        courseId,
                        authenticatedUsername
                )
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Exam not found or not created by you in this course"
                ));

        //Verify question belongs to this course and teacher.
        Question question = questionRepository
                .findByIdAndCourse_IdAndCreatedByTeacher_Username(
                        request.questionId(),
                        courseId,
                        authenticatedUsername
                )
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Question not found or not created by you in this course"
                ));

        //Prevent attaching the same question twice.
        boolean alreadyAdded = examQuestionRepository
                .existsByExam_IdAndQuestion_Id(
                        examId,
                        question.getId()
                );

        if (alreadyAdded) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Question is already added to this exam"
            );
        }

        //Build the association.
        ExamQuestion examQuestion = examQuestionMapper.toEntity(
                request,
                exam,
                question
        );

        //Save the association.
        ExamQuestion savedExamQuestion =
                examQuestionRepository.save(examQuestion);

        //Convert to DTO inside the transaction.
        return examQuestionMapper.toResponse(savedExamQuestion);
    }
}
