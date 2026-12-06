package com.exammanagement.onlineexam.mapper;

import com.exammanagement.onlineexam.dto.request.AddExamQuestionRequest;
import com.exammanagement.onlineexam.dto.response.ExamQuestionResponse;
import com.exammanagement.onlineexam.entity.Exam;
import com.exammanagement.onlineexam.entity.ExamQuestion;
import com.exammanagement.onlineexam.entity.Question;
import org.springframework.stereotype.Component;

@Component
public class ExamQuestionMapper {

    public ExamQuestion toEntity(
            AddExamQuestionRequest request,
            Exam exam,
            Question question
    ) {

        ExamQuestion examQuestion = new ExamQuestion();

        examQuestion.setExam(exam);
        examQuestion.setQuestion(question);
        examQuestion.setPoints(request.points());

        return examQuestion;
    }

    public ExamQuestionResponse toResponse(
            ExamQuestion examQuestion
    ) {

        return new ExamQuestionResponse(
                examQuestion.getId(),
                examQuestion.getExam().getId(),
                examQuestion.getQuestion().getId(),
                examQuestion.getPoints()
        );
    }
}
