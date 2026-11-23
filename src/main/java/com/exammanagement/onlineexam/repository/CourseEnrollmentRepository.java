package com.exammanagement.onlineexam.repository;

import com.exammanagement.onlineexam.entity.CourseEnrollment;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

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
}
