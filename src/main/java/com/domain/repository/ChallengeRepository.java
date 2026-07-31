package com.domain.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import com.domain.model.entities.Challenge;

public interface ChallengeRepository extends JpaRepository<Challenge, Long> {
}