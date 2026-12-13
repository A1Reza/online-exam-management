package com.exammanagement.onlineexam.mapper;

import com.exammanagement.onlineexam.dto.response.ExamAnswerResponse;
import com.exammanagement.onlineexam.entity.ExamAnswer;
import com.exammanagement.onlineexam.entity.ExamAttempt;
import com.exammanagement.onlineexam.entity.ExamQuestion;
import com.exammanagement.onlineexam.entity.QuestionOption;
import org.springframework.stereotype.Component;

import java.time.Instant;

@Component
public class ExamAnswerMapper {

    public ExamAnswer toEntity(
            ExamAttempt attempt,
            ExamQuestion examQuestion
    ) {

        ExamAnswer answer = new ExamAnswer();

        answer.setAttempt(attempt);
        answer.setExamQuestion(examQuestion);

        return answer;
    }

    public void updateMultipleChoiceAnswer(
            ExamAnswer answer,
            QuestionOption selectedOption,
            Instant updatedAt
    ) {

        answer.setSelectedOption(selectedOption);
        answer.setEssayAnswer(null);
        answer.setUpdatedAt(updatedAt);
    }

    public void updateEssayAnswer(
            ExamAnswer answer,
            String essayText,
            Instant updatedAt
    ) {

        answer.setSelectedOption(null);
        answer.setEssayAnswer(essayText);
        answer.setUpdatedAt(updatedAt);
    }

    public ExamAnswerResponse toResponse(
            ExamAnswer answer
    ) {

        Long selectedOptionId =
                answer.getSelectedOption() == null
                        ? null
                        : answer.getSelectedOption().getId();

        return new ExamAnswerResponse(
                answer.getId(),
                answer.getAttempt().getId(),
                answer.getExamQuestion().getQuestion().getId(),
                answer.getExamQuestion().getQuestion().getType(),
                selectedOptionId,
                answer.getEssayAnswer(),
                answer.getUpdatedAt()
        );
    }
}
