package com.exammanagement.onlineexam.repository;

import com.exammanagement.onlineexam.entity.ExamQuestion;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface ExamQuestionRepository
        extends JpaRepository<ExamQuestion, Long> {

    boolean existsByExam_IdAndQuestion_Id(
            Long examId,
            Long questionId
    );

    boolean existsByExam_Id(Long examId);

    boolean existsByQuestion_Id(Long questionId);

    @EntityGraph(
            attributePaths = {
                    "exam",
                    "question",
                    "question.course",
                    "question.createdByTeacher"
            }
    )
    List<ExamQuestion> findAllByExam_IdOrderByIdAsc(
            Long examId
    );

    @EntityGraph(
            attributePaths = {
                    "exam",
                    "question"
            }
    )
    Optional<ExamQuestion> findByIdAndExam_Id(
            Long examQuestionId,
            Long examId
    );

    @EntityGraph(attributePaths = "question")
    Optional<ExamQuestion> findByExam_IdAndQuestion_Id(
            Long examId,
            Long questionId
    );
}
