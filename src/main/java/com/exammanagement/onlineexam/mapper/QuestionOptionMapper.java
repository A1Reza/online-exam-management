package com.exammanagement.onlineexam.mapper;

import com.exammanagement.onlineexam.dto.request.CreateQuestionOptionRequest;
import com.exammanagement.onlineexam.dto.request.UpdateQuestionOptionRequest;
import com.exammanagement.onlineexam.dto.response.QuestionOptionResponse;
import com.exammanagement.onlineexam.entity.Question;
import com.exammanagement.onlineexam.entity.QuestionOption;
import org.springframework.stereotype.Component;

@Component
public class QuestionOptionMapper {

    public QuestionOption toEntity(
            CreateQuestionOptionRequest request,
            Question question
    ) {

        QuestionOption option = new QuestionOption();

        option.setOptionText(request.optionText().trim());
        option.setCorrect(request.correct());
        option.setQuestion(question);

        return option;
    }

    public QuestionOption toEntity(
            UpdateQuestionOptionRequest request,
            Question question
    ) {

        QuestionOption option = new QuestionOption();

        option.setOptionText(request.optionText().trim());
        option.setCorrect(request.correct());
        option.setQuestion(question);

        return option;
    }

    public void updateEntity(
            UpdateQuestionOptionRequest request,
            QuestionOption option
    ) {

        option.setOptionText(request.optionText().trim());
        option.setCorrect(request.correct());
    }

    public QuestionOptionResponse toResponse(
            QuestionOption option
    ) {

        return new QuestionOptionResponse(
                option.getId(),
                option.getOptionText(),
                option.isCorrect()
        );
    }
}
