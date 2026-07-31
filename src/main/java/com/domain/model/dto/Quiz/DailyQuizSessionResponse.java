package com.domain.model.dto.Quiz;

import com.domain.model.dto.QuizQuestion.QuizQuestionResponse;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDateTime;
import java.util.List;

// Günün bir oturumunu (1 veya 2) temsil eder: 3 soru, tamamlanma durumu, kazanılan XP.
@Getter
@Setter
@NoArgsConstructor
public class DailyQuizSessionResponse {

    private Integer sessionNumber;

    private Boolean completed;

    private Integer correctCount;

    private Integer totalQuestions;

    private Integer xpEarned;

    private LocalDateTime completedAt;

    // Oturum tamamlanmadıysa sorular gösterilir; tamamlandıysa boş dönebilir.
    private List<QuizQuestionResponse> questions;
}
