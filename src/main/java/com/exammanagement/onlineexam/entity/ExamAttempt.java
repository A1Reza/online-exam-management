package com.exammanagement.onlineexam.entity;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.Instant;

@Entity
@Table(
        name = "exam_attempt",
        uniqueConstraints = {
                @UniqueConstraint(
                        name = "uk_exam_attempt_exam_student",
                        columnNames = {
                                "exam_id",
                                "student_id"
                        }
                )
        },
        indexes = {
                @Index(
                        name = "idx_exam_attempt_student_id",
                        columnList = "student_id"
                )
        }
)
@Getter
@Setter
@NoArgsConstructor
public class ExamAttempt {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(
            fetch = FetchType.LAZY,
            optional = false
    )
    @JoinColumn(
            name = "exam_id",
            nullable = false,
            foreignKey = @ForeignKey(
                    name = "fk_exam_attempt_exam"
            )
    )
    private Exam exam;

    @ManyToOne(
            fetch = FetchType.LAZY,
            optional = false
    )
    @JoinColumn(
            name = "student_id",
            nullable = false,
            foreignKey = @ForeignKey(
                    name = "fk_exam_attempt_student"
            )
    )
    private User student;

    @NotNull
    @Enumerated(EnumType.STRING)
    @Column(
            name = "status",
            nullable = false,
            length = 30
    )
    private ExamAttemptStatus status;

    @NotNull
    @Column(
            name = "started_at",
            nullable = false,
            updatable = false
    )
    private Instant startedAt;

    @NotNull
    @Column(
            name = "expires_at",
            nullable = false
    )
    private Instant expiresAt;

    @Column(name = "submitted_at")
    private Instant submittedAt;
}
