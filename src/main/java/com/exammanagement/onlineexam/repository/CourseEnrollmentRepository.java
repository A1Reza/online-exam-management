package com.exammanagement.onlineexam.repository;

import com.exammanagement.onlineexam.entity.CourseEnrollment;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface CourseEnrollmentRepository
        extends JpaRepository<CourseEnrollment, Long> {

    boolean existsByCourse_IdAndStudent_Id(
            Long courseId,
            Long studentId
    );

    Optional<CourseEnrollment> findByCourse_IdAndStudent_Id(
            Long courseId,
            Long studentId
    );

    @EntityGraph(attributePaths = "student") //We want Spring Data JPA to also load the student information when retrieving enrollments.
    List<CourseEnrollment> findAllByCourse_IdOrderByIdAsc(
            Long courseId
    );

    long deleteByCourse_Id(Long courseId);
}
