package com.domain.model.dto.ChallengeStep;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
public class ChallengeStepRequest {

    private Long challengeId;

    private String stepDescription;

    private Integer stepNumber;

    private String expectedAction;

}