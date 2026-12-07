package com.exammanagement.onlineexam.service.impl;

import com.exammanagement.onlineexam.dto.request.AddExamQuestionRequest;
import com.exammanagement.onlineexam.dto.response.ExamQuestionDetailResponse;
import com.exammanagement.onlineexam.dto.response.ExamQuestionResponse;
import com.exammanagement.onlineexam.dto.response.ExamQuestionsResponse;
import com.exammanagement.onlineexam.entity.Exam;
import com.exammanagement.onlineexam.entity.ExamQuestion;
import com.exammanagement.onlineexam.entity.Question;
import com.exammanagement.onlineexam.entity.QuestionOption;
import com.exammanagement.onlineexam.entity.QuestionType;
import com.exammanagement.onlineexam.mapper.ExamQuestionMapper;
import com.exammanagement.onlineexam.repository.CourseRepository;
import com.exammanagement.onlineexam.repository.ExamQuestionRepository;
import com.exammanagement.onlineexam.repository.ExamRepository;
import com.exammanagement.onlineexam.repository.QuestionOptionRepository;
import com.exammanagement.onlineexam.repository.QuestionRepository;
import com.exammanagement.onlineexam.service.TeacherExamQuestionService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class TeacherExamQuestionServiceImpl
        implements TeacherExamQuestionService {

    private final CourseRepository courseRepository;
    private final ExamRepository examRepository;
    private final QuestionRepository questionRepository;
    private final QuestionOptionRepository questionOptionRepository;
    private final ExamQuestionRepository examQuestionRepository;

    private final ExamQuestionMapper examQuestionMapper;

    @Override
    @Transactional
    public ExamQuestionResponse addQuestionToExam(
            Long courseId,
            Long examId,
            String authenticatedUsername,
            AddExamQuestionRequest request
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

        Exam exam = examRepository
                .findByIdAndCourse_IdAndCreatedByTeacher_Username(
                        examId,
                        courseId,
                        authenticatedUsername
                )
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Exam not found or not created by you in this course"
                ));

        Question question = questionRepository
                .findByIdAndCourse_IdAndCreatedByTeacher_Username(
                        request.questionId(),
                        courseId,
                        authenticatedUsername
                )
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Question not found or not created by you in this course"
                ));

        boolean alreadyAdded = examQuestionRepository
                .existsByExam_IdAndQuestion_Id(
                        examId,
                        question.getId()
                );

        if (alreadyAdded) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Question is already added to this exam"
            );
        }

        ExamQuestion examQuestion = examQuestionMapper.toEntity(
                request,
                exam,
                question
        );

        ExamQuestion savedExamQuestion =
                examQuestionRepository.save(examQuestion);

        return examQuestionMapper.toResponse(savedExamQuestion);
    }

    @Override
    @Transactional(readOnly = true)
    public ExamQuestionsResponse getExamQuestions(
            Long courseId,
            Long examId,
            String authenticatedUsername
    ) {

        //Verify current course ownership.
        courseRepository
                .findByIdAndTeacher_Username(
                        courseId,
                        authenticatedUsername
                )
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Course not found or not assigned to you"
                ));

        //Verify exam belongs to this teacher and course.
        Exam exam = examRepository
                .findByIdAndCourse_IdAndCreatedByTeacher_Username(
                        examId,
                        courseId,
                        authenticatedUsername
                )
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Exam not found or not created by you in this course"
                ));

        //Load all questions assigned to the exam.
        List<ExamQuestion> examQuestions =
                examQuestionRepository
                        .findAllByExam_IdOrderByIdAsc(examId);

        //Handle an exam without questions.
        if (examQuestions.isEmpty()) {
            return examQuestionMapper.toListResponse(
                    exam,
                    List.of(),
                    BigDecimal.ZERO.setScale(2)
            );
        }

        //Collect multiple-choice question IDs.
        List<Long> multipleChoiceQuestionIds = examQuestions
                .stream()
                .map(ExamQuestion::getQuestion)
                .filter(question ->
                        question.getType() == QuestionType.MULTIPLE_CHOICE
                )
                .map(Question::getId)
                .distinct()
                .toList();

        //Fetch all MCQ options in one query.
        List<QuestionOption> options =
                multipleChoiceQuestionIds.isEmpty()
                        ? List.of()
                        : questionOptionRepository
                        .findAllByQuestion_IdInOrderByIdAsc(
                                multipleChoiceQuestionIds
                        );

        //Group options by their question IDs.
        Map<Long, List<QuestionOption>> optionsByQuestionId =
                options.stream()
                        .collect(Collectors.groupingBy(
                                option -> option.getQuestion().getId()
                        ));

        //Build question details.
        List<ExamQuestionDetailResponse> details =
                examQuestions.stream()
                        .map(examQuestion -> {

                            Long questionId =
                                    examQuestion.getQuestion().getId();

                            List<QuestionOption> questionOptions =
                                    optionsByQuestionId.getOrDefault(
                                            questionId,
                                            List.of()
                                    );

                            return examQuestionMapper.toDetailResponse(
                                    examQuestion,
                                    questionOptions
                            );
                        })
                        .toList();

        //Calculate the exact total exam points.
        BigDecimal totalPoints = examQuestions
                .stream()
                .map(ExamQuestion::getPoints)
                .reduce(
                        BigDecimal.ZERO.setScale(2),
                        BigDecimal::add
                );

        //Build the final response.
        return examQuestionMapper.toListResponse(
                exam,
                details,
                totalPoints
        );
    }
}
