package com.exammanagement.onlineexam.service;

import com.exammanagement.onlineexam.dto.request.AssignTeacherRequest;
import com.exammanagement.onlineexam.dto.request.CreateCourseRequest;
import com.exammanagement.onlineexam.dto.request.UpdateCourseRequest;
import com.exammanagement.onlineexam.dto.response.CourseResponse;
import com.exammanagement.onlineexam.entity.Course;
import com.exammanagement.onlineexam.entity.Role;
import com.exammanagement.onlineexam.entity.User;
import com.exammanagement.onlineexam.entity.UserStatus;
import com.exammanagement.onlineexam.mapper.CourseMapper;
import com.exammanagement.onlineexam.repository.CourseRepository;
import com.exammanagement.onlineexam.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.time.LocalDate;
import java.util.List;

@Service
@RequiredArgsConstructor
public class CourseService {

    private final CourseRepository courseRepository;
    private final UserRepository userRepository;
    private final CourseMapper courseMapper;

    @Transactional
    public CourseResponse createCourse(CreateCourseRequest request) {

        validateCourseDates(
                request.startDate(),
                request.endDate()
        );

        Course course = courseMapper.toEntity(request);

        Course savedCourse = courseRepository.save(course);

        return courseMapper.toResponse(savedCourse);
    }

    @Transactional(readOnly = true)
    public List<CourseResponse> getAllCourses() {

        return courseRepository.findAllByOrderByIdAsc()
                .stream()
                .map(courseMapper::toResponse)
                .toList();
    }

    @Transactional
    public CourseResponse updateCourse(
            Long courseId,
            UpdateCourseRequest request
    ) {

        Course course = courseRepository.findById(courseId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Course not found"
                ));

        validateCourseDates(
                request.startDate(),
                request.endDate()
        );

        courseMapper.updateEntity(request, course);

        Course savedCourse = courseRepository.save(course);

        return courseMapper.toResponse(savedCourse);
    }

    @Transactional
    public void deleteCourse(Long courseId) {

        Course course = courseRepository.findById(courseId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Course not found"
                ));

        courseRepository.delete(course);
    }

    @Transactional
    public CourseResponse assignTeacher(
            Long courseId,
            AssignTeacherRequest request
    ) {

        Course course = courseRepository.findById(courseId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Course not found"
                ));

        if (course.getTeacher() != null) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Course already has a teacher"
            );
        }

        User teacher = userRepository.findById(request.teacherId())
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Teacher not found"
                ));

        if (teacher.getRole() != Role.TEACHER) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "User must have TEACHER role"
            );
        }

        if (teacher.getStatus() != UserStatus.APPROVED) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Teacher must be approved"
            );
        }

        course.setTeacher(teacher);

        Course savedCourse = courseRepository.save(course);

        return courseMapper.toResponse(savedCourse);
    }

    private void validateCourseDates(
            LocalDate startDate,
            LocalDate endDate
    ) {

        if (startDate.isAfter(endDate)) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Start date must not be after end date"
            );
        }
    }
}
