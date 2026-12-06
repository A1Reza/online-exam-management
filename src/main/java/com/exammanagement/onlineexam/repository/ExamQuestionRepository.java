package com.exammanagement.onlineexam.repository;

import com.exammanagement.onlineexam.entity.ExamQuestion;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface ExamQuestionRepository
        extends JpaRepository<ExamQuestion, Long> {

    boolean existsByExam_IdAndQuestion_Id(
            Long examId,
            Long questionId
    );
}
