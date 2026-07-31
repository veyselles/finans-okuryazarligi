package com.domain.model.dto.Quiz;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.List;

@Getter
@Setter
@NoArgsConstructor
public class DailyQuizSubmitRequest {

    private Long userId;

    private Integer sessionNumber;

    private List<QuizAnswerRequest> answers;
}
