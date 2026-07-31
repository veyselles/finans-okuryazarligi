package com.domain.model.entities;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Table(name = "quiz_questions")
@Getter
@Setter
@NoArgsConstructor
public class QuizQuestion {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "QUESTION_ID")
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "QUIZ_ID", nullable = false)
    private Quiz quiz;

    @Column(name = "QUESTION_TEXT", nullable = false, length = 500)
    private String questionText;

    @Column(name = "DESCRIPTION", length = 1000)
    private String description;

    @Column(name = "OPTION_0", length = 500)
    private String option0;

    @Column(name = "OPTION_1", length = 500)
    private String option1;

    @Column(name = "OPTION_2", length = 500)
    private String option2;

    @Column(name = "OPTION_3", length = 500)
    private String option3;

    @Column(name = "CORRECT_OPTION")
    private Integer correctOption;
}