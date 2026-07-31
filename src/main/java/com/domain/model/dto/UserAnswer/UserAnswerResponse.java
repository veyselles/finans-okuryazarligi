package com.domain.model.dto.UserAnswer;

import java.time.LocalDateTime;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
public class UserAnswerResponse {

    private Long id;

    private Long userId;

    private Long questionId;

    private Integer selectedOption;

    private Boolean isCorrect;

    private LocalDateTime answeredAt;

}