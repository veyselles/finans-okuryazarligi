package com.domain.model.dto.Quiz;

import java.math.BigDecimal;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
public class QuizRequest {

    private String title;

    private String category;

    private BigDecimal rewardBalance;

    private Integer rewardScore;

    private Integer rewardXp;

}
