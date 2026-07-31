package com.domain.repository;

import com.domain.model.entities.Challenge;
import com.domain.model.entities.User;
import com.domain.model.entities.UserChallenge;
import com.domain.model.keys.UserChallengeId; // Bu import eklendi
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface UserChallengeRepository extends JpaRepository<UserChallenge, UserChallengeId> { 

    boolean existsByUserAndChallenge(User user, Challenge challenge);

    Optional<UserChallenge> findByUserAndChallenge(User user, Challenge challenge);

    List<UserChallenge> findByUser(User user);
}