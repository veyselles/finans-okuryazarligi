package com.domain.model.dto.UserChallenge;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
public class UserChallengeRequest {

    private Long userId;

    private Long challengeId;

}