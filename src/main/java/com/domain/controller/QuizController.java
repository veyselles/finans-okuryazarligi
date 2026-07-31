package com.domain.controller;

import com.domain.model.dto.Quiz.DailyQuizStatusResponse;
import com.domain.model.dto.Quiz.DailyQuizSubmitRequest;
import com.domain.model.dto.Quiz.QuizResponse;
import com.domain.model.dto.Quiz.QuizSubmitRequest;
import com.domain.model.dto.UserQuizResult.UserQuizResultResponse;
import com.domain.service.QuizService;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/quizzes")
@RequiredArgsConstructor
public class QuizController {

    private final QuizService quizService;

    @GetMapping
    public ResponseEntity<List<QuizResponse>> getQuizzes(@RequestParam(required = false) Long userId) {
        if (userId != null) {
            return ResponseEntity.ok(quizService.getDailyQuizzesForUser(userId));
        }
        return ResponseEntity.ok(quizService.getActiveQuizzes());
    }

    @GetMapping("/results")
    public ResponseEntity<List<UserQuizResultResponse>> getResults(@RequestParam Long userId) {
        return ResponseEntity.ok(quizService.getUserResults(userId));
    }

    @PostMapping("/submit")
    public ResponseEntity<QuizResponse> submitQuiz(@RequestBody QuizSubmitRequest request) {
        return ResponseEntity.ok(quizService.submitQuizResult(request));
    }

    // Günde 2 oturum x 3 soru = 6 soruluk quiz sistemi
    @GetMapping("/daily-status")
    public ResponseEntity<DailyQuizStatusResponse> getDailyStatus(@RequestParam Long userId) {
        return ResponseEntity.ok(quizService.getDailyStatus(userId));
    }

    @PostMapping("/daily-session/submit")
    public ResponseEntity<DailyQuizStatusResponse> submitDailySession(@RequestBody DailyQuizSubmitRequest request) {
        return ResponseEntity.ok(quizService.submitDailySession(request));
    }
}
