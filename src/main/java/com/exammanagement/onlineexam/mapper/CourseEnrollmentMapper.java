package com.exammanagement.onlineexam.mapper;

import com.exammanagement.onlineexam.dto.response.CourseEnrollmentResponse;
import com.exammanagement.onlineexam.entity.Course;
import com.exammanagement.onlineexam.entity.CourseEnrollment;
import com.exammanagement.onlineexam.entity.User;
import org.springframework.stereotype.Component;

@Component
public class CourseEnrollmentMapper {

    public CourseEnrollment toEntity(
            Course course,
            User student
    ) {

        CourseEnrollment enrollment = new CourseEnrollment();

        enrollment.setCourse(course);
        enrollment.setStudent(student);

        return enrollment;
    }

    public CourseEnrollmentResponse toResponse(
            CourseEnrollment enrollment
    ) {

        return new CourseEnrollmentResponse(
                enrollment.getCourse().getId(),
                enrollment.getStudent().getId()
        );
    }
}
