package com.domain.model.dto.UserAnswer;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
public class UserAnswerRequest {

    private Long userId;

    private Long questionId;

    private Integer selectedOption;

}
