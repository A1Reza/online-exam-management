package com.exammanagement.onlineexam.service;

import com.exammanagement.onlineexam.dto.request.AssignTeacherRequest;
import com.exammanagement.onlineexam.dto.request.CreateCourseRequest;
import com.exammanagement.onlineexam.dto.request.EnrollStudentRequest;
import com.exammanagement.onlineexam.dto.request.UpdateCourseRequest;
import com.exammanagement.onlineexam.dto.response.CourseEnrollmentResponse;
import com.exammanagement.onlineexam.dto.response.CourseResponse;
import com.exammanagement.onlineexam.dto.response.UserResponse;

import java.util.List;

public interface CourseService {

    CourseResponse createCourse(CreateCourseRequest request);

    List<CourseResponse> getAllCourses();

    CourseResponse updateCourse(
            Long courseId,
            UpdateCourseRequest request
    );

    void deleteCourse(Long courseId);

    CourseResponse assignTeacher(
            Long courseId,
            AssignTeacherRequest request
    );

    CourseResponse changeTeacher(
            Long courseId,
            AssignTeacherRequest request
    );

    CourseEnrollmentResponse enrollStudent(
            Long courseId,
            EnrollStudentRequest request
    );

    void removeStudent(
            Long courseId,
            Long studentId
    );

    List<UserResponse> getCourseStudents(Long courseId);

}
