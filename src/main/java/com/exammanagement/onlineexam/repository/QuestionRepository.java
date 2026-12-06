package com.exammanagement.onlineexam.repository;

import com.exammanagement.onlineexam.entity.Question;
import com.exammanagement.onlineexam.entity.QuestionType;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface QuestionRepository extends JpaRepository<Question, Long> {

    @EntityGraph(
            attributePaths = {
                    "course",
                    "createdByTeacher"
            }
    )
    List<Question> findAllByCourse_IdAndCreatedByTeacher_UsernameOrderByIdAsc(
            Long courseId,
            String username
    );

    @EntityGraph(
            attributePaths = {
                    "course",
                    "createdByTeacher"
            }
    )
    Optional<Question> findByIdAndCourse_IdAndCreatedByTeacher_UsernameAndType(
            Long questionId,
            Long courseId,
            String username,
            QuestionType type
    );

    @EntityGraph(
            attributePaths = {
                    "course",
                    "createdByTeacher"
            }
    )
    Optional<Question> findByIdAndCourse_IdAndCreatedByTeacher_Username(
            Long questionId,
            Long courseId,
            String username
    );
}
