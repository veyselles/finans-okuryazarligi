package com.domain.model.dto.Quiz;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
public class QuizAnswerRequest {

    private Long questionId;
    private Integer selectedOptionIndex;
}
