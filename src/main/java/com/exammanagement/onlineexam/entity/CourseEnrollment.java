package com.exammanagement.onlineexam.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Table(
        name = "course_enrollment",
        uniqueConstraints = {
                @UniqueConstraint(
                        name = "uk_course_enrollment_course_student",
                        columnNames = {"course_id", "student_id"}
                )
        }
)
@Getter
@Setter
@NoArgsConstructor
public class CourseEnrollment {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(
            fetch = FetchType.LAZY,
            optional = false
    )
    @JoinColumn( //Defining Foreign Keys for the Table
            name = "course_id",
            nullable = false,
            foreignKey = @ForeignKey(
                    name = "fk_enrollment_course"
            )
    )
    private Course course;

    @ManyToOne(
            fetch = FetchType.LAZY,
            optional = false
    )
    @JoinColumn(
            name = "student_id",
            nullable = false,
            foreignKey = @ForeignKey(
                    name = "fk_enrollment_student"
            )
    )
    private User student;
}
