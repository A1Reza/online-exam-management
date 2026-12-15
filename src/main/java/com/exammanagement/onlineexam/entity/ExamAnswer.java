package com.exammanagement.onlineexam.entity;

import jakarta.persistence.*;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.Instant;

@Entity
@Table(
        name = "exam_answer",
        uniqueConstraints = {
                @UniqueConstraint(
                        name = "uk_exam_answer_attempt_question",
                        columnNames = {
                                "attempt_id",
                                "exam_question_id"
                        }
                )
        },
        indexes = {
                @Index(
                        name = "idx_exam_answer_exam_question_id",
                        columnList = "exam_question_id"
                )
        }
)
@Getter
@Setter
@NoArgsConstructor
public class ExamAnswer {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotNull
    @ManyToOne(
            fetch = FetchType.LAZY,
            optional = false
    )
    @JoinColumn(
            name = "attempt_id",
            nullable = false,
            foreignKey = @ForeignKey(
                    name = "fk_exam_answer_attempt"
            )
    )
    private ExamAttempt attempt;

    @NotNull
    @ManyToOne(
            fetch = FetchType.LAZY,
            optional = false
    )
    @JoinColumn(
            name = "exam_question_id",
            nullable = false,
            foreignKey = @ForeignKey(
                    name = "fk_exam_answer_exam_question"
            )
    )
    private ExamQuestion examQuestion;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(
            name = "selected_option_id",
            foreignKey = @ForeignKey(
                    name = "fk_exam_answer_selected_option"
            )
    )
    private QuestionOption selectedOption;

    @Size(max = 10000)
    @Column(
            name = "essay_answer",
            columnDefinition = "TEXT"
    )
    private String essayAnswer;

    @NotNull
    @Column(
            name = "updated_at",
            nullable = false
    )
    private Instant updatedAt;

    @DecimalMin(value = "0.00")
    @Digits(integer = 8, fraction = 2)
    @Column(
            name = "awarded_points",
            precision = 10,
            scale = 2
    )
    private BigDecimal awardedPoints;
}
