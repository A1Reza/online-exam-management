
package com.exammanagement.onlineexam.service.impl;

import com.exammanagement.onlineexam.dto.response.ExamResponse;
import com.exammanagement.onlineexam.entity.Exam;
import com.exammanagement.onlineexam.mapper.ExamMapper;
import com.exammanagement.onlineexam.repository.CourseEnrollmentRepository;
import com.exammanagement.onlineexam.repository.ExamRepository;
import com.exammanagement.onlineexam.service.StudentExamService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@Service
@RequiredArgsConstructor
public class StudentExamServiceImpl implements StudentExamService {

    private final CourseEnrollmentRepository courseEnrollmentRepository;
    private final ExamRepository examRepository;
    private final ExamMapper examMapper;

    @Override
    @Transactional(readOnly = true)
    public List<ExamResponse> getCourseExams(
            Long courseId,
            String authenticatedUsername
    ) {

        boolean enrolled = courseEnrollmentRepository
                .existsByCourse_IdAndStudent_Username(
                        courseId,
                        authenticatedUsername
                );

        if (!enrolled) {
            throw new ResponseStatusException(
                    HttpStatus.NOT_FOUND,
                    "Course not found or student is not enrolled"
            );
        }

        List<Exam> exams = examRepository
                .findAllByCourse_IdOrderByIdAsc(courseId);

        return exams.stream()
                .map(examMapper::toResponse)
                .toList();
    }
}
