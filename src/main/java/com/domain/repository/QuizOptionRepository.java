package com.domain.repository;

import com.domain.model.entities.QuizOption;
import com.domain.model.entities.QuizQuestion;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface QuizOptionRepository extends JpaRepository<QuizOption, Long> {

    List<QuizOption> findByQuizQuestionOrderBySortOrderAsc(QuizQuestion quizQuestion);
}
