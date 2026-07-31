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
import jakarta.persistence.UniqueConstraint;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.hibernate.annotations.CreationTimestamp;
import java.time.LocalDate;
import java.time.LocalDateTime;

// Kullanıcının günlük quiz oturumlarını (günde 2 oturum x 3 soru = 6 soru) takip eder.
// SESSION_NUMBER: 1 (ilk 3 soru) veya 2 (ikinci 3 soru).
@Entity
@Table(name = "DAILY_QUIZ_SESSIONS", uniqueConstraints = @UniqueConstraint(columnNames = {"USER_ID", "SESSION_DATE", "SESSION_NUMBER"}))
@Getter
@Setter
@NoArgsConstructor
public class DailyQuizSession {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "SESSION_ID")
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "USER_ID", nullable = false)
    private User user;

    @Column(name = "SESSION_DATE", nullable = false)
    private LocalDate sessionDate;

    @Column(name = "SESSION_NUMBER", nullable = false)
    private Integer sessionNumber;

    // Bu oturuma atanan soruların ID'leri, virgülle ayrılmış (ör: "101,205,308")
    @Column(name = "QUESTION_IDS", length = 200, nullable = false)
    private String questionIds;

    @Column(name = "COMPLETED", nullable = false)
    private Boolean completed = false;

    @Column(name = "CORRECT_COUNT")
    private Integer correctCount = 0;

    @Column(name = "XP_EARNED")
    private Integer xpEarned = 0;

    @Column(name = "COMPLETED_AT")
    private LocalDateTime completedAt;

    @CreationTimestamp
    @Column(name = "CREATED_AT", updatable = false)
    private LocalDateTime createdAt;
}
