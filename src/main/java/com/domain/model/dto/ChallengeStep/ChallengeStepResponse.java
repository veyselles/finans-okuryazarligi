package com.domain.model.dto.ChallengeStep;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
public class ChallengeStepResponse {

    private Long id;

    private Long challengeId;

    private String stepDescription;

    private Integer stepNumber;

    private String expectedAction;

}