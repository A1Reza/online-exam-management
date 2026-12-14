package com.exammanagement.onlineexam.repository;

import com.exammanagement.onlineexam.entity.ExamAttempt;

import jakarta.persistence.LockModeType;

import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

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

    //Serialize operations on the same attempt.
    //In addition to verifying ownership, it locks the 'Attempt' record until the transaction concludes.
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("""
            SELECT a
            FROM ExamAttempt a
            WHERE a.id = :attemptId
              AND a.student.username = :username
            """)
    Optional<ExamAttempt> findLockedByIdAndStudentUsername(
            @Param("attemptId") Long attemptId,
            @Param("username") String username
    );
}
