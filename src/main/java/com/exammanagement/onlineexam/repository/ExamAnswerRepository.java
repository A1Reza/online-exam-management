package com.exammanagement.onlineexam.repository;

import com.exammanagement.onlineexam.entity.ExamAnswer;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface ExamAnswerRepository
        extends JpaRepository<ExamAnswer, Long> {

    Optional<ExamAnswer> findByAttempt_IdAndExamQuestion_Id(
            Long attemptId,
            Long examQuestionId
    );

    @EntityGraph(
            attributePaths = {
                    "attempt",
                    "examQuestion",
                    "examQuestion.question",
                    "selectedOption"
            }
    )
    List<ExamAnswer> findAllByAttempt_IdOrderByExamQuestion_IdAsc(
            Long attemptId
    );
}
