package com.domain.model.dto.QuizQuestion;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
public class QuizQuestionRequest {

    private Long quizId;

    private String questionText;

    private String description;


}
