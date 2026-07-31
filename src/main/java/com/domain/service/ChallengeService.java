package com.domain.service;

import com.domain.model.dto.Challenge.ChallengeResponse;
import com.domain.model.dto.UserChallenge.UserChallengeResponse;
import java.util.List;

public interface ChallengeService {
    
    void acceptChallenge(Long userId, Long challengeId);
    
    void completeChallenge(Long userId, Long challengeId);

    List<ChallengeResponse> getAllChallenges();

    com.domain.model.dto.Challenge.ChallengeResponse createChallenge(com.domain.model.dto.Challenge.ChallengeRequest request);

    List<UserChallengeResponse> getUserChallenges(Long userId);

    com.domain.model.dto.Challenge.ChallengeProgressResponse getChallengeProgress(Long userId, Long challengeId);
}
