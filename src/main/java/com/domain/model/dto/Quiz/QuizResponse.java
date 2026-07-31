package com.domain.model.dto.Quiz;

import com.domain.model.dto.QuizQuestion.QuizQuestionResponse;
import java.math.BigDecimal;
import java.util.List;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
public class QuizResponse {

    private Long id;
    private String title;
    private String description;
    private String category;
    private BigDecimal rewardBalance;
    private Integer rewardScore;
    private Integer rewardXp;
    private Boolean active;
    private List<QuizQuestionResponse> questions;

}
