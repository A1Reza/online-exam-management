package com.exammanagement.onlineexam.service.impl;

import com.exammanagement.onlineexam.dto.response.CourseResponse;
import com.exammanagement.onlineexam.mapper.CourseMapper;
import com.exammanagement.onlineexam.repository.CourseRepository;
import com.exammanagement.onlineexam.service.TeacherCourseService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class TeacherCourseServiceImpl
        implements TeacherCourseService {

    private final CourseRepository courseRepository;
    private final CourseMapper courseMapper;

    @Override
    @Transactional(readOnly = true)
    public List<CourseResponse> getAssignedCourses(String username) {

        return courseRepository
                .findAllByTeacher_UsernameOrderByIdAsc(username)
                .stream()
                .map(courseMapper::toResponse)
                .toList();
    }
}
