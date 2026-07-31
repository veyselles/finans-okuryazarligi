package com.domain.model.dto.Challenge;

import com.domain.model.enums.Difficulty;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;

@Getter
@Setter
@NoArgsConstructor
public class ChallengeRequest {

    private String title;

    private String description;

    private Difficulty difficulty;

    private BigDecimal rewardAmount;

    private Integer rewardXp;
    
    // Yeni: optional start/end times (ISO)
    private java.time.LocalDateTime startAt;
    private java.time.LocalDateTime endAt;
    private Long creatorId;

    // Otomatik doğrulama şartı (opsiyonel). Belirtilmezse NONE kabul edilir ve
    // eski manuel "tamamla" davranışı geçerli olur.
    private com.domain.model.enums.ChallengeCriteriaType criteriaType;
    private BigDecimal targetValue;

}