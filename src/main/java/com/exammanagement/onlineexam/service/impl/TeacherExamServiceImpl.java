package com.exammanagement.onlineexam.service.impl;

import com.exammanagement.onlineexam.dto.request.CreateExamRequest;
import com.exammanagement.onlineexam.dto.request.UpdateExamRequest;
import com.exammanagement.onlineexam.dto.response.ExamResponse;
import com.exammanagement.onlineexam.entity.Course;
import com.exammanagement.onlineexam.entity.Exam;
import com.exammanagement.onlineexam.entity.User;
import com.exammanagement.onlineexam.mapper.ExamMapper;
import com.exammanagement.onlineexam.repository.CourseRepository;
import com.exammanagement.onlineexam.repository.ExamQuestionRepository;
import com.exammanagement.onlineexam.repository.ExamRepository;
import com.exammanagement.onlineexam.service.ExamContentProtectionService;
import com.exammanagement.onlineexam.service.TeacherExamService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@Service
@RequiredArgsConstructor
public class TeacherExamServiceImpl implements TeacherExamService {

    private final ExamRepository examRepository;
    private final CourseRepository courseRepository;
    private final ExamQuestionRepository examQuestionRepository;
    private final ExamMapper examMapper;
    private final ExamContentProtectionService examContentProtectionService;

    @Override
    @Transactional
    public ExamResponse createExam(
            Long courseId,
            String authenticatedUsername,
            CreateExamRequest request
    ) {

        Course course = courseRepository
                .findByIdAndTeacher_Username(
                        courseId,
                        authenticatedUsername
                )
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Course not found or not assigned to you"
                ));

        User teacher = course.getTeacher();

        Exam exam = examMapper.toEntity(
                request,
                course,
                teacher
        );

        return examMapper.toResponse(
                examRepository.save(exam)
        );
    }

    @Override
    @Transactional(readOnly = true)
    public List<ExamResponse> getCreatedExams(
            Long courseId,
            String authenticatedUsername
    ) {

        courseRepository
                .findByIdAndTeacher_Username(
                        courseId,
                        authenticatedUsername
                )
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Course not found or not assigned to you"
                ));

        return examRepository
                .findAllByCourse_IdAndCreatedByTeacher_UsernameOrderByIdAsc(
                        courseId,
                        authenticatedUsername
                )
                .stream()
                .map(examMapper::toResponse)
                .toList();
    }

    @Override
    @Transactional
    public ExamResponse updateExam(
            Long courseId,
            Long examId,
            String authenticatedUsername,
            UpdateExamRequest request
    ) {

        courseRepository
                .findByIdAndTeacher_Username(
                        courseId,
                        authenticatedUsername
                )
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Course not found or not assigned to you"
                ));

        Exam exam = examRepository
                .findByIdAndCourse_IdAndCreatedByTeacher_Username(
                        examId,
                        courseId,
                        authenticatedUsername
                )
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Exam not found or not created by you"
                ));

        //Freeze exam settings after the first attempt.
        examContentProtectionService.ensureExamEditable(examId);

        examMapper.updateEntity(request, exam);

        return examMapper.toResponse(
                examRepository.save(exam)
        );
    }

    @Override
    @Transactional
    public void deleteExam(
            Long courseId,
            Long examId,
            String authenticatedUsername
    ) {

        courseRepository
                .findByIdAndTeacher_Username(
                        courseId,
                        authenticatedUsername
                )
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Course not found or not assigned to you"
                ));

        Exam exam = examRepository
                .findByIdAndCourse_IdAndCreatedByTeacher_Username(
                        examId,
                        courseId,
                        authenticatedUsername
                )
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Exam not found or not created by you"
                ));

        //Even a previously completed attempt keeps this exam protected.
        examContentProtectionService.ensureExamEditable(examId);

        //Restrict deletion while the exam contains questions.
        if (examQuestionRepository.existsByExam_Id(examId)) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Exam contains questions. Remove its questions first"
            );
        }

        examRepository.delete(exam);
    }
}
