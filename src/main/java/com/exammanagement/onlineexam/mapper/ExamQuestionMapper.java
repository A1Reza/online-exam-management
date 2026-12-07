package com.exammanagement.onlineexam.mapper;

import com.exammanagement.onlineexam.dto.request.AddExamQuestionRequest;
import com.exammanagement.onlineexam.dto.request.UpdateExamQuestionPointsRequest;
import com.exammanagement.onlineexam.dto.response.ExamQuestionDetailResponse;
import com.exammanagement.onlineexam.dto.response.ExamQuestionResponse;
import com.exammanagement.onlineexam.dto.response.ExamQuestionsResponse;
import com.exammanagement.onlineexam.entity.Exam;
import com.exammanagement.onlineexam.entity.ExamQuestion;
import com.exammanagement.onlineexam.entity.Question;
import com.exammanagement.onlineexam.entity.QuestionOption;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.util.List;

@Component
@RequiredArgsConstructor
public class ExamQuestionMapper {

    private final QuestionMapper questionMapper;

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

    public void updatePoints(
            UpdateExamQuestionPointsRequest request,
            ExamQuestion examQuestion
    ) {

        examQuestion.setPoints(request.points());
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

    public ExamQuestionDetailResponse toDetailResponse(
            ExamQuestion examQuestion,
            List<QuestionOption> options
    ) {

        return new ExamQuestionDetailResponse(
                examQuestion.getId(),
                examQuestion.getPoints(),
                questionMapper.toResponse(
                        examQuestion.getQuestion(),
                        options
                )
        );
    }

    public ExamQuestionsResponse toListResponse(
            Exam exam,
            List<ExamQuestionDetailResponse> questions,
            BigDecimal totalPoints
    ) {

        return new ExamQuestionsResponse(
                exam.getId(),
                exam.getCourse().getId(),
                questions.size(),
                totalPoints,
                questions
        );
    }
}
