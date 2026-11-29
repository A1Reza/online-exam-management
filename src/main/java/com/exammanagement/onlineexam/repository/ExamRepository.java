package com.exammanagement.onlineexam.repository;

import com.exammanagement.onlineexam.entity.Exam;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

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
}
