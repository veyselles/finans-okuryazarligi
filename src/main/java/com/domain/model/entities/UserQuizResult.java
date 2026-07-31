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
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Table(name = "USER_QUIZ_RESULTS", uniqueConstraints = @UniqueConstraint(columnNames = {"USER_ID", "QUIZ_ID"}))
@Getter
@Setter
@NoArgsConstructor
public class UserQuizResult {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "RESULT_ID")
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "USER_ID", nullable = false)
    private User user;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "QUIZ_ID", nullable = false)
    private Quiz quiz;

    @Column(name = "SCORE_PERCENTAGE", precision = 5, scale = 2, nullable = false)
    private BigDecimal scorePercentage;

    @Column(name = "TIME_TAKEN_SECONDS")
    private Integer timeTakenSeconds;

    @CreationTimestamp
    @Column(name = "COMPLETED_AT", updatable = false)
    private LocalDateTime completedAt;
}