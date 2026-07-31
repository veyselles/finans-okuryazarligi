package com.domain.repository;

import com.domain.model.entities.DailyQuizSession;
import com.domain.model.entities.User;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

public interface DailyQuizSessionRepository extends JpaRepository<DailyQuizSession, Long> {

    List<DailyQuizSession> findByUserAndSessionDate(User user, LocalDate sessionDate);

    Optional<DailyQuizSession> findByUserAndSessionDateAndSessionNumber(User user, LocalDate sessionDate, Integer sessionNumber);

    List<DailyQuizSession> findByUser(User user);
}
