package com.domain.model.dto.Challenge;

import com.domain.model.enums.Difficulty;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;

@Getter
@Setter
@NoArgsConstructor
public class ChallengeResponse {

    private Long id;

    private String title;

    private String description;

    private Difficulty difficulty;

    private BigDecimal rewardAmount;

    private Integer rewardXp;

    private java.time.LocalDateTime startAt;
    private java.time.LocalDateTime endAt;
    private Long creatorId;

    private com.domain.model.enums.ChallengeCriteriaType criteriaType;
    private BigDecimal targetValue;

}