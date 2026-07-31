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
import jakarta.persistence.UniqueConstraint;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.hibernate.annotations.CreationTimestamp;
import java.time.LocalDateTime;

@Entity
@Table(name = "USER_ANSWERS", uniqueConstraints = @UniqueConstraint(columnNames = {"USER_ID", "QUESTION_ID"}))
@Getter
@Setter
@NoArgsConstructor
public class UserAnswer {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "ANSWER_ID")
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "USER_ID", nullable = false)
    private User user;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "QUESTION_ID", nullable = false)
    private QuizQuestion question;

    @Column(name = "SELECTED_OPTION", nullable = false)
    private Integer selectedOption;

    @Column(name = "IS_CORRECT", nullable = false)
    private Boolean isCorrect;

    @CreationTimestamp
    @Column(name = "ANSWERED_AT", updatable = false)
    private LocalDateTime answeredAt;
}