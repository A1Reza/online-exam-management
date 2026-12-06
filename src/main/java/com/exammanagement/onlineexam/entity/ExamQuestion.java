package com.exammanagement.onlineexam.entity;

import jakarta.persistence.*;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;

@Entity
@Table(
        name = "exam_question",
        uniqueConstraints = {
                @UniqueConstraint(
                        name = "uk_exam_question_exam_question",
                        columnNames = {
                                "exam_id",
                                "question_id"
                        }
                )
        },
        indexes = {
                @Index(
                        name = "idx_exam_question_question_id",
                        columnList = "question_id"
                )
        }
)
@Getter
@Setter
@NoArgsConstructor
public class ExamQuestion {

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
                    name = "fk_exam_question_exam"
            )
    )
    private Exam exam;

    @ManyToOne(
            fetch = FetchType.LAZY,
            optional = false
    )
    @JoinColumn(
            name = "question_id",
            nullable = false,
            foreignKey = @ForeignKey(
                    name = "fk_exam_question_question"
            )
    )
    private Question question;

    @NotNull
    @DecimalMin(
            value = "0.01",
            message = "Question points must be greater than zero"
    )
    @Digits(
            integer = 8,
            fraction = 2,
            message = "Points must have at most 8 integer digits and 2 decimal places"
    )
    @Column(
            name = "points",
            nullable = false,
            precision = 10,
            scale = 2 //numeric(10,2)
    )
    private BigDecimal points;
}
