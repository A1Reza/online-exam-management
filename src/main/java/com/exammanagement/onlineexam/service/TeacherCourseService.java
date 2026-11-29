package com.exammanagement.onlineexam.service;

import com.exammanagement.onlineexam.dto.response.CourseResponse;

import java.util.List;

public interface TeacherCourseService {

    List<CourseResponse> getAssignedCourses(String username);

}
