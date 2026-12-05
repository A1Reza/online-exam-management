package com.exammanagement.onlineexam.repository;

import com.exammanagement.onlineexam.entity.Question;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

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
}
