package com.domain.service;

import com.domain.model.dto.Quiz.DailyQuizStatusResponse;
import com.domain.model.dto.Quiz.DailyQuizSubmitRequest;
import com.domain.model.dto.Quiz.QuizResponse;
import com.domain.model.dto.Quiz.QuizSubmitRequest;
import com.domain.model.dto.UserQuizResult.UserQuizResultResponse;
import java.util.List;

public interface QuizService {
    List<QuizResponse> getActiveQuizzes();
    List<QuizResponse> getDailyQuizzesForUser(Long userId);
    List<UserQuizResultResponse> getUserResults(Long userId);
    QuizResponse submitQuizResult(QuizSubmitRequest request);

    DailyQuizStatusResponse getDailyStatus(Long userId);
    DailyQuizStatusResponse submitDailySession(DailyQuizSubmitRequest request);
}
