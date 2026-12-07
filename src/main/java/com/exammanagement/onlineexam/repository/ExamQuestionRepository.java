package com.exammanagement.onlineexam.repository;

import com.exammanagement.onlineexam.entity.ExamQuestion;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ExamQuestionRepository
        extends JpaRepository<ExamQuestion, Long> {

    boolean existsByExam_IdAndQuestion_Id(
            Long examId,
            Long questionId
    );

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
}
