package com.domain.model.entities;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Table(name = "quizzes")
@Getter
@Setter
@NoArgsConstructor
public class Quiz {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "QUIZ_ID")
    private Long id;

    @Column(name = "TITLE", nullable = false, length = 200)
    private String title;

    @Column(name = "CATEGORY", nullable = false, length = 100)
    private String category;

    @Column(name = "REWARD_BALANCE", precision = 10, scale = 2)
    private BigDecimal rewardBalance = BigDecimal.ZERO;

    @Column(name = "REWARD_SCORE")
    private Integer rewardScore = 0;

    @Column(name = "REWARD_XP")
    private Integer rewardXp = 0;

    @Column(name = "DESCRIPTION", length = 1000)
    private String description;

    @Column(name = "IS_ACTIVE")
    private Boolean active = true;

    @Column(name = "CREATED_AT")
    private LocalDateTime createdAt = LocalDateTime.now();
}