package com.domain.model.dto.Quiz;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.List;

@Getter
@Setter
@NoArgsConstructor
public class QuizSubmitRequest {
    private Long userId;
    private Long quizId;
    private Integer score;
    private List<QuizAnswerRequest> answers;
}
