package com.exammanagement.onlineexam.mapper;

import com.exammanagement.onlineexam.dto.request.CreateExamRequest;
import com.exammanagement.onlineexam.dto.request.UpdateExamRequest;
import com.exammanagement.onlineexam.dto.response.ExamResponse;
import com.exammanagement.onlineexam.entity.Course;
import com.exammanagement.onlineexam.entity.Exam;
import com.exammanagement.onlineexam.entity.User;
import org.springframework.stereotype.Component;

@Component
public class ExamMapper {

    public Exam toEntity(
            CreateExamRequest request,
            Course course,
            User teacher
    ) {

        Exam exam = new Exam();

        exam.setTitle(request.title().trim());
        exam.setDescription(request.description().trim());
        exam.setDurationMinutes(request.durationMinutes());

        exam.setCourse(course);
        exam.setCreatedByTeacher(teacher);

        return exam;
    }

    public ExamResponse toResponse(Exam exam) {

        return new ExamResponse(
                exam.getId(),
                exam.getTitle(),
                exam.getDescription(),
                exam.getDurationMinutes(),
                exam.getCourse().getId(),
                exam.getCreatedByTeacher().getId()
        );
    }

    public void updateEntity(
            UpdateExamRequest request,
            Exam exam
    ) {

        exam.setTitle(request.title().trim());
        exam.setDescription(request.description().trim());
        exam.setDurationMinutes(request.durationMinutes());
    }
}
