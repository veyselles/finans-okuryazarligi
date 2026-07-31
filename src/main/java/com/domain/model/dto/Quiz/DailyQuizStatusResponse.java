package com.domain.model.dto.Quiz;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.List;

// Kullanıcının bugünkü 2 quiz oturumunun (toplam 6 soru) genel durumu.
@Getter
@Setter
@NoArgsConstructor
public class DailyQuizStatusResponse {

    private List<DailyQuizSessionResponse> sessions;

    private int totalQuestionsToday;

    private int totalAnsweredToday;

    private int totalCorrectToday;

    private int totalXpEarnedToday;

    private boolean allSessionsCompleted;
}
