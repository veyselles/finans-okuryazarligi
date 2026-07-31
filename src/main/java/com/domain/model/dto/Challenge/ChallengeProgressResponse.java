package com.domain.model.dto.Challenge;

import com.domain.model.enums.ChallengeCriteriaType;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;

// Bir kullanıcının bir görevin otomatik doğrulama şartını ne kadar sağladığını gösterir.
@Getter
@Setter
@NoArgsConstructor
public class ChallengeProgressResponse {

    private Long challengeId;
    private ChallengeCriteriaType criteriaType;
    private BigDecimal currentValue;
    private BigDecimal targetValue;
    private boolean completed;

    public ChallengeProgressResponse(Long challengeId, ChallengeCriteriaType criteriaType,
                                      BigDecimal currentValue, BigDecimal targetValue, boolean completed) {
        this.challengeId = challengeId;
        this.criteriaType = criteriaType;
        this.currentValue = currentValue;
        this.targetValue = targetValue;
        this.completed = completed;
    }
}
