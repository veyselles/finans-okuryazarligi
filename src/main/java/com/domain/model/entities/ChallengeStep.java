package com.domain.model.entities;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Table(name = "CHALLENGE_STEPS")
@Getter
@Setter
@NoArgsConstructor
public class ChallengeStep {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "STEP_ID")
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "CHALLENGE_ID", nullable = false)
    private Challenge challenge;

    @Column(name = "STEP_DESCRIPTION", nullable = false, length = 1000)
    private String stepDescription;

    @Column(name = "STEP_NUMBER")
    private Integer stepNumber;

    @Column(name = "EXPECTED_ACTION", length = 1000)
    private String expectedAction;
}