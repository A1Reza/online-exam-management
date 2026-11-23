package com.exammanagement.onlineexam.mapper;

import com.exammanagement.onlineexam.dto.request.CreateCourseRequest;
import com.exammanagement.onlineexam.dto.request.UpdateCourseRequest;
import com.exammanagement.onlineexam.dto.response.CourseResponse;
import com.exammanagement.onlineexam.entity.Course;
import org.springframework.stereotype.Component;

@Component
public class CourseMapper {

    public Course toEntity(CreateCourseRequest request) {

        Course course = new Course();

        course.setTitle(request.title().trim());
        course.setStartDate(request.startDate());
        course.setEndDate(request.endDate());

        return course;
    }

    public CourseResponse toResponse(Course course) {

        Long teacherId = course.getTeacher() == null
                ? null
                : course.getTeacher().getId();

        return new CourseResponse(
                course.getId(),
                course.getTitle(),
                course.getStartDate(),
                course.getEndDate(),
                teacherId
        );
    }

    public void updateEntity(
            UpdateCourseRequest request,
            Course course
    ) {

        course.setTitle(request.title().trim());
        course.setStartDate(request.startDate());
        course.setEndDate(request.endDate());
    }
}
