package com.domain.model.entities;

import com.domain.model.enums.Difficulty;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import java.math.BigDecimal;

@Entity
@Table(name = "CHALLENGES")
@Getter
@Setter
@NoArgsConstructor
public class Challenge {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "CHALLENGE_ID")
    private Long id;

    @Column(name = "TITLE", nullable = false, length = 200)
    private String title;

    @Column(name = "DESCRIPTION", length = 1000)
    private String description;

    @Enumerated(EnumType.STRING)
    @Column(name = "DIFFICULTY", length = 20)
    private Difficulty difficulty;

    @Column(name = "REWARD_AMOUNT", precision = 10, scale = 2)
    private BigDecimal rewardAmount = BigDecimal.ZERO;

    @Column(name = "REWARD_XP")
    private Integer rewardXp = 100;

    // Yeni alanlar: başlangıç ve bitiş zamanı, oluşturucu ve finalized flag
    @Column(name = "CREATOR_ID")
    private Long creatorId;

    @Column(name = "START_AT")
    private java.time.LocalDateTime startAt;

    @Column(name = "END_AT")
    private java.time.LocalDateTime endAt;

    @Column(name = "IS_FINALIZED")
    private Boolean finalized = false;

    // Görev tamamlama şartının sistem tarafından otomatik doğrulanması için.
    @Enumerated(EnumType.STRING)
    @Column(name = "CRITERIA_TYPE", length = 40)
    private com.domain.model.enums.ChallengeCriteriaType criteriaType = com.domain.model.enums.ChallengeCriteriaType.NONE;

    @Column(name = "TARGET_VALUE", precision = 15, scale = 2)
    private BigDecimal targetValue;
}