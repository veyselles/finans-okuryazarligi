package com.domain.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import com.domain.model.entities.ChallengeStep;

public interface ChallengeStepRepository extends JpaRepository<ChallengeStep, Long> {
}