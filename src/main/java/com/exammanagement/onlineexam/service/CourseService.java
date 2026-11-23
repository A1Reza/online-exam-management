package com.exammanagement.onlineexam.service;

import com.exammanagement.onlineexam.dto.request.CreateCourseRequest;
import com.exammanagement.onlineexam.dto.response.CourseResponse;
import com.exammanagement.onlineexam.entity.Course;
import com.exammanagement.onlineexam.mapper.CourseMapper;
import com.exammanagement.onlineexam.repository.CourseRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@Service
@RequiredArgsConstructor
public class CourseService {

    private final CourseRepository courseRepository;
    private final CourseMapper courseMapper;

    @Transactional
    public CourseResponse createCourse(CreateCourseRequest request) {

        if (request.startDate().isAfter(request.endDate())) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Start date must not be after end date"
            );
        }

        Course course = courseMapper.toEntity(request);

        Course savedCourse = courseRepository.save(course);

        return courseMapper.toResponse(savedCourse);
    }

    //This approach is compatible with Spring's transaction management and ensures that data transformation does not depend on the `EntityManager` remaining open within the controller.
    @Transactional(readOnly = true)
    public List<CourseResponse> getAllCourses() {

        return courseRepository.findAllByOrderByIdAsc()
                .stream()
                .map(courseMapper::toResponse)
                .toList();
    }
}
