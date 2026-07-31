package com.domain.model.dto.QuizQuestion;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class QuizOptionResponse {
    private Long id;
    private String label;
    private String optionText;
}
