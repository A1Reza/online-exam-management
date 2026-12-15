package com.exammanagement.onlineexam.service.impl;

import com.exammanagement.onlineexam.dto.request.CreateEssayQuestionRequest;
import com.exammanagement.onlineexam.dto.request.CreateMultipleChoiceQuestionRequest;
import com.exammanagement.onlineexam.dto.request.UpdateEssayQuestionRequest;
import com.exammanagement.onlineexam.dto.request.UpdateMultipleChoiceQuestionRequest;
import com.exammanagement.onlineexam.dto.request.UpdateQuestionOptionRequest;
import com.exammanagement.onlineexam.dto.response.QuestionResponse;
import com.exammanagement.onlineexam.entity.Course;
import com.exammanagement.onlineexam.entity.Question;
import com.exammanagement.onlineexam.entity.QuestionOption;
import com.exammanagement.onlineexam.entity.QuestionType;
import com.exammanagement.onlineexam.entity.User;
import com.exammanagement.onlineexam.mapper.QuestionMapper;
import com.exammanagement.onlineexam.mapper.QuestionOptionMapper;
import com.exammanagement.onlineexam.repository.CourseRepository;
import com.exammanagement.onlineexam.repository.ExamQuestionRepository;
import com.exammanagement.onlineexam.repository.QuestionOptionRepository;
import com.exammanagement.onlineexam.repository.QuestionRepository;
import com.exammanagement.onlineexam.service.ExamContentProtectionService;
import com.exammanagement.onlineexam.service.TeacherQuestionService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.function.Function;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class TeacherQuestionServiceImpl
        implements TeacherQuestionService {

    private final CourseRepository courseRepository;
    private final QuestionRepository questionRepository;
    private final QuestionOptionRepository questionOptionRepository;
    private final ExamQuestionRepository examQuestionRepository;

    private final QuestionMapper questionMapper;
    private final QuestionOptionMapper questionOptionMapper;
    private final ExamContentProtectionService examContentProtectionService;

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

    @Override
    @Transactional
    public QuestionResponse updateMultipleChoiceQuestion(
            Long courseId,
            Long questionId,
            String authenticatedUsername,
            UpdateMultipleChoiceQuestionRequest request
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

        Question question = questionRepository
                .findByIdAndCourse_IdAndCreatedByTeacher_UsernameAndType(
                        questionId,
                        courseId,
                        authenticatedUsername,
                        QuestionType.MULTIPLE_CHOICE
                )
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Multiple-choice question not found or not owned by you"
                ));

        //Protect text, correct options and option IDs after first attempt.
        examContentProtectionService.ensureQuestionEditable(questionId);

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

        List<QuestionOption> existingOptions =
                questionOptionRepository
                        .findAllByQuestion_IdInOrderByIdAsc(
                                List.of(questionId)
                        );

        Map<Long, QuestionOption> existingById =
                existingOptions.stream()
                        .collect(Collectors.toMap(
                                QuestionOption::getId,
                                Function.identity()
                        ));

        Set<Long> retainedOptionIds = new HashSet<>();
        List<QuestionOption> updatedOptions = new ArrayList<>();

        for (UpdateQuestionOptionRequest optionRequest
                : request.options()) {

            if (optionRequest.id() == null) {

                QuestionOption newOption =
                        questionOptionMapper.toEntity(
                                optionRequest,
                                question
                        );

                updatedOptions.add(newOption);
                continue;
            }

            Long optionId = optionRequest.id();

            if (!retainedOptionIds.add(optionId)) {
                throw new ResponseStatusException(
                        HttpStatus.BAD_REQUEST,
                        "Duplicate option ID: " + optionId
                );
            }

            QuestionOption existingOption = existingById.get(optionId);

            if (existingOption == null) {
                throw new ResponseStatusException(
                        HttpStatus.BAD_REQUEST,
                        "Option does not belong to this question: " + optionId
                );
            }

            questionOptionMapper.updateEntity(
                    optionRequest,
                    existingOption
            );

            updatedOptions.add(existingOption);
        }

        List<QuestionOption> removedOptions = existingOptions
                .stream()
                .filter(option ->
                        !retainedOptionIds.contains(option.getId())
                )
                .toList();

        questionMapper.updateEntity(request, question);

        questionOptionRepository.deleteAll(removedOptions);

        Question savedQuestion = questionRepository.save(question);

        List<QuestionOption> savedOptions =
                questionOptionRepository.saveAll(updatedOptions);

        return questionMapper.toResponse(
                savedQuestion,
                savedOptions
        );
    }

    @Override
    @Transactional
    public QuestionResponse updateEssayQuestion(
            Long courseId,
            Long questionId,
            String authenticatedUsername,
            UpdateEssayQuestionRequest request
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

        Question question = questionRepository
                .findByIdAndCourse_IdAndCreatedByTeacher_UsernameAndType(
                        questionId,
                        courseId,
                        authenticatedUsername,
                        QuestionType.ESSAY
                )
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Essay question not found or not owned by you"
                ));

        //Prevent edits to questions referenced by started exams.
        examContentProtectionService.ensureQuestionEditable(questionId);

        if (request.title().trim().length() < 3) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Question title must contain at least 3 characters"
            );
        }

        questionMapper.updateEntity(request, question);

        Question savedQuestion = questionRepository.save(question);

        return questionMapper.toResponse(
                savedQuestion,
                List.of()
        );
    }

    @Override
    @Transactional
    public void deleteQuestion(
            Long courseId,
            Long questionId,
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

        Question question = questionRepository
                .findByIdAndCourse_IdAndCreatedByTeacher_Username(
                        questionId,
                        courseId,
                        authenticatedUsername
                )
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Question not found or not created by you"
                ));

        //Check linked attempts before deleting a bank question.
        examContentProtectionService.ensureQuestionEditable(questionId);

        //Restrict deletion while the question is used in exams.
        if (examQuestionRepository.existsByQuestion_Id(questionId)) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Question is used in an exam. Remove its exam assignments first"
            );
        }

        List<QuestionOption> options = questionOptionRepository
                .findAllByQuestion_IdInOrderByIdAsc(
                        List.of(questionId)
                );

        if (!options.isEmpty()) {
            questionOptionRepository.deleteAll(options);
            questionOptionRepository.flush();
        }

        questionRepository.delete(question);
    }
}
