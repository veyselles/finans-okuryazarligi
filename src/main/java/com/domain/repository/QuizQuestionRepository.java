package com.domain.repository;

import com.domain.model.entities.Quiz;
import com.domain.model.entities.QuizQuestion;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface QuizQuestionRepository extends JpaRepository<QuizQuestion, Long> {

    List<QuizQuestion> findByQuizOrderByIdAsc(Quiz quiz);
}