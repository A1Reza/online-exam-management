package com.exammanagement.onlineexam.service.impl;

import com.exammanagement.onlineexam.dto.response.CourseResponse;
import com.exammanagement.onlineexam.entity.CourseEnrollment;
import com.exammanagement.onlineexam.mapper.CourseMapper;
import com.exammanagement.onlineexam.repository.CourseEnrollmentRepository;
import com.exammanagement.onlineexam.service.StudentCourseService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class StudentCourseServiceImpl
        implements StudentCourseService {

    private final CourseEnrollmentRepository courseEnrollmentRepository;
    private final CourseMapper courseMapper;

    @Override
    @Transactional(readOnly = true)
    public List<CourseResponse> getEnrolledCourses(
            String authenticatedUsername
    ) {

        List<CourseEnrollment> enrollments =
                courseEnrollmentRepository
                        .findAllByStudent_UsernameOrderByCourse_IdAsc(
                                authenticatedUsername
                        );

        return enrollments.stream()
                .map(CourseEnrollment::getCourse)
                .map(courseMapper::toResponse)
                .toList();
    }
}
