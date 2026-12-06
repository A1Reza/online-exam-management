package com.exammanagement.onlineexam.mapper;

import com.exammanagement.onlineexam.dto.request.CreateEssayQuestionRequest;
import com.exammanagement.onlineexam.dto.request.CreateMultipleChoiceQuestionRequest;
import com.exammanagement.onlineexam.dto.request.UpdateEssayQuestionRequest;
import com.exammanagement.onlineexam.dto.request.UpdateMultipleChoiceQuestionRequest;
import com.exammanagement.onlineexam.dto.response.QuestionResponse;
import com.exammanagement.onlineexam.entity.Course;
import com.exammanagement.onlineexam.entity.Question;
import com.exammanagement.onlineexam.entity.QuestionOption;
import com.exammanagement.onlineexam.entity.QuestionType;
import com.exammanagement.onlineexam.entity.User;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
@RequiredArgsConstructor
public class QuestionMapper {

    private final QuestionOptionMapper questionOptionMapper;

    public Question toEntity(
            CreateMultipleChoiceQuestionRequest request,
            Course course,
            User teacher
    ) {

        Question question = new Question();

        question.setTitle(request.title().trim());
        question.setQuestionText(request.questionText().trim());
        question.setType(QuestionType.MULTIPLE_CHOICE);

        question.setCourse(course);
        question.setCreatedByTeacher(teacher);

        return question;
    }

    public Question toEntity(
            CreateEssayQuestionRequest request,
            Course course,
            User teacher
    ) {

        Question question = new Question();

        question.setTitle(request.title().trim());
        question.setQuestionText(request.questionText().trim());
        question.setType(QuestionType.ESSAY);

        question.setCourse(course);
        question.setCreatedByTeacher(teacher);

        return question;
    }

    public void updateEntity(
            UpdateMultipleChoiceQuestionRequest request,
            Question question
    ) {

        question.setTitle(request.title().trim());
        question.setQuestionText(request.questionText().trim());
    }

    public void updateEntity(
            UpdateEssayQuestionRequest request,
            Question question
    ) {

        question.setTitle(request.title().trim());
        question.setQuestionText(request.questionText().trim());
    }

    public QuestionResponse toResponse(
            Question question,
            List<QuestionOption> options
    ) {

        return new QuestionResponse(
                question.getId(),
                question.getTitle(),
                question.getQuestionText(),
                question.getType(),
                question.getCourse().getId(),
                question.getCreatedByTeacher().getId(),
                options.stream()
                        .map(questionOptionMapper::toResponse)
                        .toList()
        );
    }
}
