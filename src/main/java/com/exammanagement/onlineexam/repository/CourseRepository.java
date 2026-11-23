package com.exammanagement.onlineexam.repository;

import com.exammanagement.onlineexam.entity.Course;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface CourseRepository extends JpaRepository<Course, Long> {

    //In addition to preventing access to unloaded associations, this approach avoids the generation of separate queries for the teacher of each course during this operation.
    @EntityGraph(attributePaths = "teacher") //We should not encounter a LazyInitializationException in the future.
    List<Course> findAllByOrderByIdAsc();

}
//`@EntityGraph` is an official feature of Spring Data JPA used to specify the required relationships when reading an entity.