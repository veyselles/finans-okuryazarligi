package com.domain.model.entities;

import com.domain.model.enums.ChallengeStatus;
import com.domain.model.keys.UserChallengeId;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.Id;
import jakarta.persistence.IdClass;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.hibernate.annotations.CreationTimestamp;
import java.time.LocalDateTime;

@Entity
@Table(name = "USER_CHALLENGES")
@IdClass(UserChallengeId.class)
@Getter
@Setter
@NoArgsConstructor
public class UserChallenge {
    @Id
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "USER_ID")
    private User user;

    @Id
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "CHALLENGE_ID")
    private Challenge challenge;

    @Enumerated(EnumType.STRING)
    @Column(name = "STATUS", length = 20)
    private ChallengeStatus status = ChallengeStatus.ACCEPTED;

    @CreationTimestamp
    @Column(name = "ACCEPTED_AT", updatable = false)
    private LocalDateTime acceptedAt;

    @Column(name = "COMPLETED_AT")
    private LocalDateTime completedAt;
}