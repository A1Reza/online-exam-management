package com.exammanagement.onlineexam.service.impl;

import com.exammanagement.onlineexam.dto.request.CreateEssayQuestionRequest;
import com.exammanagement.onlineexam.dto.request.CreateMultipleChoiceQuestionRequest;
import com.exammanagement.onlineexam.dto.response.QuestionResponse;
import com.exammanagement.onlineexam.entity.Course;
import com.exammanagement.onlineexam.entity.Question;
import com.exammanagement.onlineexam.entity.QuestionOption;
import com.exammanagement.onlineexam.entity.QuestionType;
import com.exammanagement.onlineexam.entity.User;
import com.exammanagement.onlineexam.mapper.QuestionMapper;
import com.exammanagement.onlineexam.mapper.QuestionOptionMapper;
import com.exammanagement.onlineexam.repository.CourseRepository;
import com.exammanagement.onlineexam.repository.QuestionOptionRepository;
import com.exammanagement.onlineexam.repository.QuestionRepository;
import com.exammanagement.onlineexam.service.TeacherQuestionService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class TeacherQuestionServiceImpl
        implements TeacherQuestionService {

    private final CourseRepository courseRepository;
    private final QuestionRepository questionRepository;
    private final QuestionOptionRepository questionOptionRepository;

    private final QuestionMapper questionMapper;
    private final QuestionOptionMapper questionOptionMapper;

    @Override
    @Transactional
    public QuestionResponse createMultipleChoiceQuestion(
            Long courseId,
            String authenticatedUsername,
            CreateMultipleChoiceQuestionRequest request
    ) {

        Course course = courseRepository
                .findByIdAndTeacher_Username(
                        courseId,
                        authenticatedUsername
                )
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Course not found or not assigned to you"
                ));

        if (request.title().trim().length() < 3) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Question title must contain at least 3 characters"
            );
        }

        long correctCount = request.options()
                .stream()
                .filter(option -> Boolean.TRUE.equals(option.correct()))
                .count();

        if (correctCount != 1) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Exactly one option must be correct"
            );
        }

        User teacher = course.getTeacher();

        Question question = questionMapper.toEntity(
                request,
                course,
                teacher
        );

        Question savedQuestion = questionRepository.save(question);

        List<QuestionOption> options = request.options()
                .stream()
                .map(option -> questionOptionMapper.toEntity(
                        option,
                        savedQuestion
                ))
                .toList();

        List<QuestionOption> savedOptions =
                questionOptionRepository.saveAll(options);

        return questionMapper.toResponse(
                savedQuestion,
                savedOptions
        );
    }

    @Override
    @Transactional
    public QuestionResponse createEssayQuestion(
            Long courseId,
            String authenticatedUsername,
            CreateEssayQuestionRequest request
    ) {

        Course course = courseRepository
                .findByIdAndTeacher_Username(
                        courseId,
                        authenticatedUsername
                )
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Course not found or not assigned to you"
                ));

        if (request.title().trim().length() < 3) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Question title must contain at least 3 characters"
            );
        }

        User teacher = course.getTeacher();

        Question question = questionMapper.toEntity(
                request,
                course,
                teacher
        );

        Question savedQuestion = questionRepository.save(question);

        return questionMapper.toResponse(
                savedQuestion,
                List.of()
        );
    }

    @Override
    @Transactional(readOnly = true)
    public List<QuestionResponse> getCreatedQuestions(
            Long courseId,
            String authenticatedUsername
    ) {

        courseRepository
                .findByIdAndTeacher_Username(
                        courseId,
                        authenticatedUsername
                )
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Course not found or not assigned to you"
                ));

        List<Question> questions = questionRepository
                .findAllByCourse_IdAndCreatedByTeacher_UsernameOrderByIdAsc(
                        courseId,
                        authenticatedUsername
                );

        if (questions.isEmpty()) {
            return List.of();
        }

        List<Long> questionIds = questions.stream()
                .map(Question::getId)
                .toList();

        List<QuestionOption> options = questionOptionRepository
                .findAllByQuestion_IdInOrderByIdAsc(questionIds);

        Map<Long, List<QuestionOption>> optionsByQuestionId =
                options.stream()
                        .collect(Collectors.groupingBy(
                                option -> option.getQuestion().getId()
                        ));

        return questions.stream()
                .map(question -> {

                    List<QuestionOption> questionOptions =
                            question.getType() == QuestionType.ESSAY
                                    ? List.of()
                                    : optionsByQuestionId.getOrDefault(
                                    question.getId(),
                                    List.of()
                            );

                    return questionMapper.toResponse(
                            question,
                            questionOptions
                    );
                })
                .toList();
    }
}
