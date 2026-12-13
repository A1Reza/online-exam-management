package com.exammanagement.onlineexam.service;

import com.exammanagement.onlineexam.dto.response.CourseResponse;

import java.util.List;

public interface StudentCourseService {

    List<CourseResponse> getEnrolledCourses(
            String authenticatedUsername
    );
}
