package com.exammanagement.onlineexam.repository;

import com.exammanagement.onlineexam.entity.Exam;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface ExamRepository extends JpaRepository<Exam, Long> {

    @EntityGraph(
            attributePaths = {
                    "course",
                    "createdByTeacher"
            }
    )
    List<Exam> findAllByCourse_IdAndCreatedByTeacher_UsernameOrderByIdAsc(
            Long courseId,
            String username
    );

    @EntityGraph(
            attributePaths = {
                    "course",
                    "createdByTeacher"
            }
    )
    Optional<Exam> findByIdAndCourse_IdAndCreatedByTeacher_Username(
            Long examId,
            Long courseId,
            String username
    );

    @EntityGraph(
            attributePaths = {
                    "course",
                    "createdByTeacher"
            }
    )
    List<Exam> findAllByCourse_IdOrderByIdAsc(
            Long courseId
    );

    Optional<Exam> findByIdAndCourse_Id(
            Long examId,
            Long courseId
    );
}
