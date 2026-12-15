package com.exammanagement.onlineexam.repository;

import com.exammanagement.onlineexam.entity.ExamAttempt;
import com.exammanagement.onlineexam.entity.ExamAttemptStatus;

import jakarta.persistence.LockModeType;

import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.Instant;
import java.util.List;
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

    //Lock the attempt during student operations.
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

    //Preserved for compatibility.
    //Do not call this bulk update from the scheduler anymore:
    //it bypasses creation of unanswered ExamAnswer rows.
    @Deprecated
    @Modifying
    @Query("""
            UPDATE ExamAttempt a
            SET a.status = :expiredStatus
            WHERE a.status = :activeStatus
              AND a.expiresAt <= :serverTime
            """)
    int markOverdueAttemptsExpired(
            @Param("activeStatus") ExamAttemptStatus activeStatus,
            @Param("expiredStatus") ExamAttemptStatus expiredStatus,
            @Param("serverTime") Instant serverTime
    );

    //Lock a limited batch of overdue attempts.
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("""
            SELECT a
            FROM ExamAttempt a
            WHERE a.status = :activeStatus
              AND a.expiresAt <= :serverTime
            ORDER BY a.id ASC
            """)
    List<ExamAttempt> findOverdueAttemptsForUpdate(
            @Param("activeStatus") ExamAttemptStatus activeStatus,
            @Param("serverTime") Instant serverTime,
            Pageable pageable
            /*
            In the new method, we use `Pageable` so that the scheduler processes a maximum specified number of attempts during each execution,
            preventing the creation of an excessively large transaction.
            */
    );

    boolean existsByExam_Id(Long examId);

    //Fetch exam participants with student data.
    @EntityGraph(attributePaths = "student")
    List<ExamAttempt> findAllByExam_IdOrderByIdAsc(
            Long examId
    );
}
