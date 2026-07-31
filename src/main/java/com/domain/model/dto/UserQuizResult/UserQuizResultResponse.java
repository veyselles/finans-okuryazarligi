package com.domain.model.dto.UserQuizResult;

import java.math.BigDecimal;
import java.time.LocalDateTime;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
public class UserQuizResultResponse {

    private Long quizId;

    private String quizTitle;

    private BigDecimal scorePercentage;

    private LocalDateTime completedAt;

}