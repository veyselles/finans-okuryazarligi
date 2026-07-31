package com.domain.model.dto.UserChallenge;

import com.domain.model.enums.ChallengeStatus;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDateTime;

@Getter
@Setter
@NoArgsConstructor
public class UserChallengeResponse {

    private Long userId;

    private Long challengeId;

    private ChallengeStatus status;

    private LocalDateTime acceptedAt;

    private LocalDateTime completedAt;

}