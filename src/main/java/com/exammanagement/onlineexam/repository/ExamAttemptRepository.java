package com.exammanagement.onlineexam.repository;

import com.exammanagement.onlineexam.entity.ExamAttempt;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import org.springframework.data.jpa.repository.EntityGraph;
import java.util.Optional;

@Repository
public interface ExamAttemptRepository
        extends JpaRepository<ExamAttempt, Long> {

    boolean existsByExam_IdAndStudent_Id(
            Long examId,
            Long studentId
    );

    @EntityGraph(
            attributePaths = {
                    "exam",
                    "exam.course"
            }
    )
    Optional<ExamAttempt> findByIdAndStudent_Username(
            Long attemptId,
            String username
    );
}
