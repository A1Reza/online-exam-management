package com.exammanagement.onlineexam.repository;

import com.exammanagement.onlineexam.entity.Course;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface CourseRepository extends JpaRepository<Course, Long> {

    @EntityGraph(attributePaths = "teacher")
    List<Course> findAllByOrderByIdAsc();

    @EntityGraph(attributePaths = "teacher")
    List<Course> findAllByTeacher_UsernameOrderByIdAsc(
            String username
    );

    @EntityGraph(attributePaths = "teacher")
    Optional<Course> findByIdAndTeacher_Username(
            Long courseId,
            String username
    );
}
