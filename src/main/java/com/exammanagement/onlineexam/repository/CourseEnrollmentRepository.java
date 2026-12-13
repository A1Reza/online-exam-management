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

    long deleteByCourse_Id(Long courseId);

    @EntityGraph(attributePaths = "student")
    List<CourseEnrollment> findAllByCourse_IdOrderByIdAsc(
            Long courseId
    );

    @EntityGraph(
            attributePaths = {
                    "course",
                    "course.teacher"
            }
    )
    List<CourseEnrollment> findAllByStudent_UsernameOrderByCourse_IdAsc(
            String username
    );

    boolean existsByCourse_IdAndStudent_Username(
            Long courseId,
            String username
    );

    @EntityGraph(attributePaths = "student")
    Optional<CourseEnrollment> findByCourse_IdAndStudent_Username(
            Long courseId,
            String username
    );
}
//Derived Query
