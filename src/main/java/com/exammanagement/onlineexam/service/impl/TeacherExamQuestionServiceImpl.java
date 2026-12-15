package com.exammanagement.onlineexam.service.impl;

import com.exammanagement.onlineexam.dto.request.AddExamQuestionRequest;
import com.exammanagement.onlineexam.dto.request.UpdateExamQuestionPointsRequest;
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
import com.exammanagement.onlineexam.service.ExamContentProtectionService;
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
    private final ExamContentProtectionService examContentProtectionService;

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

        //Lock the question and destination exam before changing assignments.
        examContentProtectionService.ensureQuestionCanBeAssigned(
                examId,
                question.getId()
        );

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

        List<ExamQuestion> examQuestions =
                examQuestionRepository
                        .findAllByExam_IdOrderByIdAsc(examId);

        if (examQuestions.isEmpty()) {
            return examQuestionMapper.toListResponse(
                    exam,
                    List.of(),
                    BigDecimal.ZERO.setScale(2)
            );
        }

        List<Long> multipleChoiceQuestionIds = examQuestions
                .stream()
                .map(ExamQuestion::getQuestion)
                .filter(question ->
                        question.getType() == QuestionType.MULTIPLE_CHOICE
                )
                .map(Question::getId)
                .distinct()
                .toList();

        List<QuestionOption> options =
                multipleChoiceQuestionIds.isEmpty()
                        ? List.of()
                        : questionOptionRepository
                        .findAllByQuestion_IdInOrderByIdAsc(
                                multipleChoiceQuestionIds
                        );

        Map<Long, List<QuestionOption>> optionsByQuestionId =
                options.stream()
                        .collect(Collectors.groupingBy(
                                option -> option.getQuestion().getId()
                        ));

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

        BigDecimal totalPoints = examQuestions
                .stream()
                .map(ExamQuestion::getPoints)
                .reduce(
                        BigDecimal.ZERO.setScale(2),
                        BigDecimal::add
                );

        return examQuestionMapper.toListResponse(
                exam,
                details,
                totalPoints
        );
    }

    @Override
    @Transactional
    public ExamQuestionResponse updateExamQuestionPoints(
            Long courseId,
            Long examId,
            Long examQuestionId,
            String authenticatedUsername,
            UpdateExamQuestionPointsRequest request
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

        examRepository
                .findByIdAndCourse_IdAndCreatedByTeacher_Username(
                        examId,
                        courseId,
                        authenticatedUsername
                )
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Exam not found or not created by you in this course"
                ));

        ExamQuestion examQuestion = examQuestionRepository
                .findByIdAndExam_Id(
                        examQuestionId,
                        examId
                )
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Question assignment not found in this exam"
                ));

        //No point changes after an exam has an attempt.
        examContentProtectionService.ensureExamEditable(examId);

        examQuestionMapper.updatePoints(
                request,
                examQuestion
        );

        ExamQuestion savedExamQuestion =
                examQuestionRepository.save(examQuestion);

        return examQuestionMapper.toResponse(savedExamQuestion);
    }

    @Override
    @Transactional
    public void removeQuestionFromExam(
            Long courseId,
            Long examId,
            Long examQuestionId,
            String authenticatedUsername
    ) {

        //Check current course ownership.
        courseRepository
                .findByIdAndTeacher_Username(
                        courseId,
                        authenticatedUsername
                )
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Course not found or not assigned to you"
                ));

        //Check exam ownership and course.
        examRepository
                .findByIdAndCourse_IdAndCreatedByTeacher_Username(
                        examId,
                        courseId,
                        authenticatedUsername
                )
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Exam not found or not created by you in this course"
                ));

        //Find the association in this exact exam.
        ExamQuestion examQuestion = examQuestionRepository
                .findByIdAndExam_Id(
                        examQuestionId,
                        examId
                )
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Question assignment not found in this exam"
                ));

        //Do not remove a question after an exam has an attempt.
        examContentProtectionService.ensureExamEditable(examId);

        //Delete ONLY the association.
        examQuestionRepository.delete(examQuestion);
    }
}
