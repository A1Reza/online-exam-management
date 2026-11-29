package com.exammanagement.onlineexam.service.impl;

import com.exammanagement.onlineexam.dto.request.AssignTeacherRequest;
import com.exammanagement.onlineexam.dto.request.CreateCourseRequest;
import com.exammanagement.onlineexam.dto.request.EnrollStudentRequest;
import com.exammanagement.onlineexam.dto.request.UpdateCourseRequest;
import com.exammanagement.onlineexam.dto.response.CourseEnrollmentResponse;
import com.exammanagement.onlineexam.dto.response.CourseResponse;
import com.exammanagement.onlineexam.dto.response.UserResponse;
import com.exammanagement.onlineexam.entity.Course;
import com.exammanagement.onlineexam.entity.CourseEnrollment;
import com.exammanagement.onlineexam.entity.Role;
import com.exammanagement.onlineexam.entity.User;
import com.exammanagement.onlineexam.entity.UserStatus;
import com.exammanagement.onlineexam.mapper.CourseEnrollmentMapper;
import com.exammanagement.onlineexam.mapper.CourseMapper;
import com.exammanagement.onlineexam.mapper.UserMapper;
import com.exammanagement.onlineexam.repository.CourseEnrollmentRepository;
import com.exammanagement.onlineexam.repository.CourseRepository;
import com.exammanagement.onlineexam.repository.UserRepository;
import com.exammanagement.onlineexam.service.CourseService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.time.LocalDate;
import java.util.List;

@Service
@RequiredArgsConstructor
public class CourseServiceImpl implements CourseService {

    private final CourseRepository courseRepository;
    private final UserRepository userRepository;
    private final CourseEnrollmentRepository enrollmentRepository;

    private final CourseMapper courseMapper;
    private final CourseEnrollmentMapper enrollmentMapper;
    private final UserMapper userMapper;

    @Override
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

    @Override
    @Transactional(readOnly = true)
    public List<CourseResponse> getAllCourses() {

        return courseRepository.findAllByOrderByIdAsc()
                .stream()
                .map(courseMapper::toResponse)
                .toList();
    }

    @Override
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

    @Override
    @Transactional
    public void deleteCourse(Long courseId) {

        Course course = courseRepository.findById(courseId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Course not found"
                ));

        enrollmentRepository.deleteByCourse_Id(courseId);

        courseRepository.delete(course);
    }

    @Override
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

    @Override
    @Transactional
    public CourseResponse changeTeacher(
            Long courseId,
            AssignTeacherRequest request
    ) {

        Course course = courseRepository.findById(courseId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Course not found"
                ));

        if (course.getTeacher() == null) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Course has no assigned teacher"
            );
        }

        User newTeacher = userRepository.findById(request.teacherId())
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Teacher not found"
                ));

        if (newTeacher.getRole() != Role.TEACHER) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "User must have TEACHER role"
            );
        }

        if (newTeacher.getStatus() != UserStatus.APPROVED) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Teacher must be approved"
            );
        }

        if (course.getTeacher().getId().equals(newTeacher.getId())) {
            return courseMapper.toResponse(course);
        }

        course.setTeacher(newTeacher);

        Course savedCourse = courseRepository.save(course);

        return courseMapper.toResponse(savedCourse);
    }

    @Override
    @Transactional
    public CourseEnrollmentResponse enrollStudent(
            Long courseId,
            EnrollStudentRequest request
    ) {

        Course course = courseRepository.findById(courseId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Course not found"
                ));

        User student = userRepository.findById(request.studentId())
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Student not found"
                ));

        if (student.getRole() != Role.STUDENT) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "User must have STUDENT role"
            );
        }

        if (student.getStatus() != UserStatus.APPROVED) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Student must be approved"
            );
        }

        if (enrollmentRepository.existsByCourse_IdAndStudent_Id(
                courseId,
                student.getId()
        )) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Student is already enrolled in this course"
            );
        }

        CourseEnrollment enrollment =
                enrollmentMapper.toEntity(course, student);

        CourseEnrollment savedEnrollment =
                enrollmentRepository.save(enrollment);

        return enrollmentMapper.toResponse(savedEnrollment);
    }

    @Override
    @Transactional
    public void removeStudent(
            Long courseId,
            Long studentId
    ) {

        if (!courseRepository.existsById(courseId)) {
            throw new ResponseStatusException(
                    HttpStatus.NOT_FOUND,
                    "Course not found"
            );
        }

        CourseEnrollment enrollment =
                enrollmentRepository.findByCourse_IdAndStudent_Id(
                        courseId,
                        studentId
                ).orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Student is not enrolled in this course"
                ));

        enrollmentRepository.delete(enrollment);
    }

    @Override
    @Transactional(readOnly = true)
    public List<UserResponse> getCourseStudents(Long courseId) {

        if (!courseRepository.existsById(courseId)) {
            throw new ResponseStatusException(
                    HttpStatus.NOT_FOUND,
                    "Course not found"
            );
        }

        return enrollmentRepository.findAllByCourse_IdOrderByIdAsc(courseId)
                .stream()
                .map(CourseEnrollment::getStudent)
                .map(userMapper::toResponse)
                .toList();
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
