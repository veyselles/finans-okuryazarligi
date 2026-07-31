package com.domain.model.dto.QuizQuestion;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.List;

@Getter
@Setter
@NoArgsConstructor
public class QuizQuestionResponse {

    private Long id;
    private Long quizId;
    private String questionText;
    private String description;
    private List<QuizOptionResponse> options;

}