package com.domain.service.impl;

import com.domain.exception.InvalidRequestException;
import com.domain.exception.ResourceNotFoundException;
import com.domain.model.dto.Quiz.DailyQuizStatusResponse;
import com.domain.model.dto.Quiz.DailyQuizSessionResponse;
import com.domain.model.dto.Quiz.DailyQuizSubmitRequest;
import com.domain.model.dto.Quiz.QuizResponse;
import com.domain.model.dto.Quiz.QuizSubmitRequest;
import com.domain.model.dto.QuizQuestion.QuizOptionResponse;
import com.domain.model.dto.QuizQuestion.QuizQuestionResponse;
import com.domain.model.dto.Quiz.QuizAnswerRequest;
import com.domain.model.dto.UserQuizResult.UserQuizResultResponse;
import com.domain.model.entities.DailyQuizSession;
import com.domain.model.entities.Quiz;
import com.domain.model.entities.QuizQuestion;
import com.domain.model.entities.User;
import com.domain.model.entities.UserAnswer;
import com.domain.model.entities.UserQuizResult;
import com.domain.model.enums.CurrencyCode;
import com.domain.repository.DailyQuizSessionRepository;
import com.domain.repository.QuizQuestionRepository;
import com.domain.repository.QuizRepository;
import com.domain.repository.UserAnswerRepository;
import com.domain.repository.UserQuizResultRepository;
import com.domain.service.QuizService;
import com.domain.service.UserService;
import com.domain.service.WalletService;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class QuizServiceImpl implements QuizService {

    private final QuizRepository quizRepository;
    private final QuizQuestionRepository quizQuestionRepository;
    private final UserQuizResultRepository userQuizResultRepository;
    private final DailyQuizSessionRepository dailyQuizSessionRepository;
    private final UserAnswerRepository userAnswerRepository;
    private final UserService userService;
    private final WalletService walletService;

    private static final int QUESTIONS_PER_SESSION = 3;
    private static final int SESSIONS_PER_DAY = 2;
    private static final int XP_PER_CORRECT_ANSWER = 15;
    private static final BigDecimal BALANCE_PER_CORRECT_ANSWER = BigDecimal.valueOf(3);

    @Override
    public List<QuizResponse> getActiveQuizzes() {
        return quizRepository.findAll().stream()
                .filter(quiz -> quiz.getActive() == null || Boolean.TRUE.equals(quiz.getActive()))
                .sorted((a, b) -> {
                if (a.getCreatedAt() == null && b.getCreatedAt() == null) {
                    return 0;
                }
                if (a.getCreatedAt() == null) {
                    return 1;
                }
                if (b.getCreatedAt() == null) {
                    return -1;
                }
                return b.getCreatedAt().compareTo(a.getCreatedAt());
                })
                .map(this::toResponse)
                .collect(Collectors.toList());
    }

    private static final int DAILY_QUIZ_LIMIT = 3;

    @Override
    public List<QuizResponse> getDailyQuizzesForUser(Long userId) {
        List<QuizResponse> activeQuizzes = getActiveQuizzes();
        if (activeQuizzes.size() <= DAILY_QUIZ_LIMIT) {
            return activeQuizzes;
        }

  
        long userSeed = userId != null ? userId : 0L;
        long daySeed = LocalDateTime.now().toLocalDate().toEpochDay();
        long seed = userSeed * 1_000_003L + daySeed;

        List<QuizResponse> shuffled = new java.util.ArrayList<>(activeQuizzes);
        java.util.Collections.shuffle(shuffled, new java.util.Random(seed));
        return shuffled.stream().limit(DAILY_QUIZ_LIMIT).collect(Collectors.toList());
    }

    @Override
    public List<UserQuizResultResponse> getUserResults(Long userId) {
        User user = userService.getUserById(userId);
        return userQuizResultRepository.findAll().stream()
                .filter(result -> result.getUser() != null && result.getUser().getId().equals(user.getId()))
                .map(this::toUserResultResponse)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional
    public QuizResponse submitQuizResult(QuizSubmitRequest request) {
        User user = userService.getUserById(request.getUserId());
        Quiz quiz = quizRepository.findById(request.getQuizId())
                .orElseThrow(() -> new ResourceNotFoundException("quiz.not.found", request.getQuizId()));

        BigDecimal percent = calculateScorePercent(quiz, request.getAnswers());
        if (percent.compareTo(BigDecimal.ZERO) <= 0) {
            percent = BigDecimal.ZERO;
        }

        UserQuizResult result = userQuizResultRepository.findAll().stream()
                .filter(existing -> existing.getUser() != null && existing.getUser().getId().equals(user.getId()) && existing.getQuiz() != null && existing.getQuiz().getId().equals(quiz.getId()))
                .findFirst()
                .orElseGet(UserQuizResult::new);

        result.setUser(user);
        result.setQuiz(quiz);
        result.setScorePercentage(percent);
        result.setCompletedAt(LocalDateTime.now());
        userQuizResultRepository.save(result);

        if (percent.compareTo(BigDecimal.valueOf(50)) >= 0 && quiz.getRewardXp() != null && quiz.getRewardXp() > 0) {
            userService.addXpToUser(user.getId(), quiz.getRewardXp());
        }
        if (percent.compareTo(BigDecimal.valueOf(50)) >= 0 && quiz.getRewardBalance() != null && quiz.getRewardBalance().signum() > 0) {
            walletService.addBalance(user.getId(), CurrencyCode.TRY, quiz.getRewardBalance());
        }

        return toResponse(quiz);
    }

    private BigDecimal calculateScorePercent(Quiz quiz, List<QuizAnswerRequest> answers) {
        if (answers == null || answers.isEmpty()) {
            return normalizeScore(null);
        }

        List<QuizQuestion> questions = quizQuestionRepository.findByQuizOrderByIdAsc(quiz);
        if (questions.isEmpty()) {
            return BigDecimal.ZERO;
        }

        Map<Long, Integer> submittedAnswers = answers.stream()
                .filter(answer -> answer != null && answer.getQuestionId() != null && answer.getSelectedOptionIndex() != null)
                .collect(Collectors.toMap(QuizAnswerRequest::getQuestionId, QuizAnswerRequest::getSelectedOptionIndex, (first, second) -> first));

        long correctCount = questions.stream()
                .filter(question -> {
                    Integer selectedOptionIndex = submittedAnswers.get(question.getId());
                    return selectedOptionIndex != null && selectedOptionIndex.equals(question.getCorrectOption());
                })
                .count();

        return BigDecimal.valueOf(correctCount)
                .multiply(BigDecimal.valueOf(100))
                .divide(BigDecimal.valueOf(questions.size()), 2, RoundingMode.HALF_UP);
    }

    private BigDecimal normalizeScore(Integer score) {
        if (score == null) {
            return BigDecimal.ZERO;
        }
        if (score <= 1) {
            return BigDecimal.valueOf(score).multiply(BigDecimal.valueOf(100)).setScale(2, RoundingMode.HALF_UP);
        }
        return BigDecimal.valueOf(Math.min(score, 100)).setScale(2, RoundingMode.HALF_UP);
    }

    private QuizResponse toResponse(Quiz quiz) {
        QuizResponse response = new QuizResponse();
        response.setId(quiz.getId());
        response.setTitle(quiz.getTitle());
        response.setDescription(quiz.getDescription());
        response.setCategory(quiz.getCategory());
        response.setRewardBalance(quiz.getRewardBalance());
        response.setRewardScore(quiz.getRewardScore());
        response.setRewardXp(quiz.getRewardXp());
        response.setActive(quiz.getActive());
        response.setQuestions(quizQuestionRepository.findByQuizOrderByIdAsc(quiz).stream()
                .map(this::toQuestionResponse)
                .collect(Collectors.toList()));
        return response;
    }

    private QuizQuestionResponse toQuestionResponse(QuizQuestion question) {
        QuizQuestionResponse response = new QuizQuestionResponse();
        response.setId(question.getId());
        response.setQuizId(question.getQuiz() != null ? question.getQuiz().getId() : null);
        response.setQuestionText(question.getQuestionText());
        response.setDescription(question.getDescription());
        response.setOptions(createOptionResponses(question));
        return response;
    }

    private List<QuizOptionResponse> createOptionResponses(QuizQuestion question) {
        return List.of(
                new QuizOptionResponse(0L, labelForOptionIndex(0), question.getOption0()),
                new QuizOptionResponse(1L, labelForOptionIndex(1), question.getOption1()),
                new QuizOptionResponse(2L, labelForOptionIndex(2), question.getOption2()),
                new QuizOptionResponse(3L, labelForOptionIndex(3), question.getOption3())
        ).stream()
                .filter(option -> option.getOptionText() != null && !option.getOptionText().trim().isEmpty())
                .collect(Collectors.toList());
    }

    private String labelForOptionIndex(int index) {
        return switch (index) {
            case 0 -> "A";
            case 1 -> "B";
            case 2 -> "C";
            case 3 -> "D";
            default -> "?";
        };
    }

    private UserQuizResultResponse toUserResultResponse(UserQuizResult result) {
        UserQuizResultResponse response = new UserQuizResultResponse();
        response.setQuizId(result.getQuiz() != null ? result.getQuiz().getId() : null);
        response.setQuizTitle(result.getQuiz() != null ? result.getQuiz().getTitle() : null);
        response.setScorePercentage(result.getScorePercentage());
        response.setCompletedAt(result.getCompletedAt());
        return response;
    }


    @Override
    @Transactional
    public DailyQuizStatusResponse getDailyStatus(Long userId) {
        User user = userService.getUserById(userId);
        LocalDate today = LocalDate.now();

        List<DailyQuizSessionResponse> sessionResponses = new ArrayList<>();
        int totalAnswered = 0;
        int totalCorrect = 0;
        int totalXp = 0;
        boolean allCompleted = true;

        for (int sessionNumber = 1; sessionNumber <= SESSIONS_PER_DAY; sessionNumber++) {
            DailyQuizSession session = getOrCreateSession(user, today, sessionNumber);
            sessionResponses.add(toSessionResponse(session));

            if (Boolean.TRUE.equals(session.getCompleted())) {
                totalAnswered += QUESTIONS_PER_SESSION;
                totalCorrect += session.getCorrectCount() == null ? 0 : session.getCorrectCount();
                totalXp += session.getXpEarned() == null ? 0 : session.getXpEarned();
            } else {
                allCompleted = false;
            }
        }

        DailyQuizStatusResponse status = new DailyQuizStatusResponse();
        status.setSessions(sessionResponses);
        status.setTotalQuestionsToday(SESSIONS_PER_DAY * QUESTIONS_PER_SESSION);
        status.setTotalAnsweredToday(totalAnswered);
        status.setTotalCorrectToday(totalCorrect);
        status.setTotalXpEarnedToday(totalXp);
        status.setAllSessionsCompleted(allCompleted);
        return status;
    }

    @Override
    @Transactional
    public DailyQuizStatusResponse submitDailySession(DailyQuizSubmitRequest request) {
        if (request == null || request.getUserId() == null || request.getSessionNumber() == null) {
            throw new InvalidRequestException("invalid.trade.parameters");
        }
        if (request.getSessionNumber() < 1 || request.getSessionNumber() > SESSIONS_PER_DAY) {
            throw new InvalidRequestException("invalid.trade.parameters");
        }

        User user = userService.getUserById(request.getUserId());
        LocalDate today = LocalDate.now();

        DailyQuizSession session = getOrCreateSession(user, today, request.getSessionNumber());
        if (Boolean.TRUE.equals(session.getCompleted())) {
            // Zaten tamamlanmış — tekrar puan/ödül verme, sadece güncel durumu döndür.
            return getDailyStatus(request.getUserId());
        }

        List<Long> questionIds = parseQuestionIds(session.getQuestionIds());
        List<QuizQuestion> questions = quizQuestionRepository.findAllById(questionIds);
        Map<Long, QuizQuestion> questionById = questions.stream()
                .collect(Collectors.toMap(QuizQuestion::getId, q -> q));

        Map<Long, Integer> submitted = (request.getAnswers() == null ? List.<QuizAnswerRequest>of() : request.getAnswers()).stream()
                .filter(a -> a != null && a.getQuestionId() != null && a.getSelectedOptionIndex() != null)
                .collect(Collectors.toMap(QuizAnswerRequest::getQuestionId, QuizAnswerRequest::getSelectedOptionIndex, (a, b) -> a));

        int correctCount = 0;
        for (Long questionId : questionIds) {
            QuizQuestion question = questionById.get(questionId);
            if (question == null) continue;

            Integer selected = submitted.get(questionId);
            boolean isCorrect = selected != null && selected.equals(question.getCorrectOption());
            if (isCorrect) correctCount++;

            // Kullanıcının bu soruyu bir daha görmemesi için cevabını kaydet
            // (aynı soru daha önce cevaplanmışsa güncelle, yoksa yeni kayıt aç).
            UserAnswer existingAnswer = userAnswerRepository.findAll().stream()
                    .filter(ua -> ua.getUser() != null && ua.getUser().getId().equals(user.getId())
                            && ua.getQuestion() != null && ua.getQuestion().getId().equals(questionId))
                    .findFirst()
                    .orElseGet(UserAnswer::new);
            existingAnswer.setUser(user);
            existingAnswer.setQuestion(question);
            existingAnswer.setSelectedOption(selected == null ? -1 : selected);
            existingAnswer.setIsCorrect(isCorrect);
            userAnswerRepository.save(existingAnswer);
        }

        int xpEarned = correctCount * XP_PER_CORRECT_ANSWER;
        BigDecimal balanceEarned = BALANCE_PER_CORRECT_ANSWER.multiply(BigDecimal.valueOf(correctCount));

        session.setCompleted(true);
        session.setCorrectCount(correctCount);
        session.setXpEarned(xpEarned);
        session.setCompletedAt(LocalDateTime.now());
        dailyQuizSessionRepository.save(session);

        
        if (xpEarned > 0) {
            userService.addXpToUser(user.getId(), xpEarned);
        }
        if (balanceEarned.signum() > 0) {
            walletService.addBalance(user.getId(), CurrencyCode.TRY, balanceEarned);
        }

        return getDailyStatus(request.getUserId());
    }

    private DailyQuizSession getOrCreateSession(User user, LocalDate date, int sessionNumber) {
        return dailyQuizSessionRepository.findByUserAndSessionDateAndSessionNumber(user, date, sessionNumber)
                .orElseGet(() -> createSession(user, date, sessionNumber));
    }

    private DailyQuizSession createSession(User user, LocalDate date, int sessionNumber) {
  
        Set<Long> usedTodayIds = new HashSet<>();
        List<DailyQuizSession> todaysSessions = dailyQuizSessionRepository.findByUserAndSessionDate(user, date);
        for (DailyQuizSession s : todaysSessions) {
            usedTodayIds.addAll(parseQuestionIds(s.getQuestionIds()));
        }

      
        Set<Long> answeredEverIds = userAnswerRepository.findAll().stream()
                .filter(ua -> ua.getUser() != null && ua.getUser().getId().equals(user.getId()))
                .map(ua -> ua.getQuestion() != null ? ua.getQuestion().getId() : null)
                .filter(java.util.Objects::nonNull)
                .collect(Collectors.toSet());

        List<QuizQuestion> allActiveQuestions = quizQuestionRepository.findAll().stream()
                .filter(q -> q.getQuiz() != null && (q.getQuiz().getActive() == null || Boolean.TRUE.equals(q.getQuiz().getActive())))
                .filter(q -> !usedTodayIds.contains(q.getId()))
                .collect(Collectors.toList());

        List<QuizQuestion> unansweredPool = allActiveQuestions.stream()
                .filter(q -> !answeredEverIds.contains(q.getId()))
                .collect(Collectors.toList());

        List<QuizQuestion> pool = unansweredPool.size() >= QUESTIONS_PER_SESSION ? unansweredPool : allActiveQuestions;

        List<QuizQuestion> shuffled = new ArrayList<>(pool);
        Collections.shuffle(shuffled);

        List<Long> selectedIds = shuffled.stream()
                .limit(QUESTIONS_PER_SESSION)
                .map(QuizQuestion::getId)
                .collect(Collectors.toList());

        DailyQuizSession session = new DailyQuizSession();
        session.setUser(user);
        session.setSessionDate(date);
        session.setSessionNumber(sessionNumber);
        session.setQuestionIds(selectedIds.stream().map(String::valueOf).collect(Collectors.joining(",")));
        session.setCompleted(false);
        session.setCorrectCount(0);
        session.setXpEarned(0);

        return dailyQuizSessionRepository.save(session);
    }

    private List<Long> parseQuestionIds(String csv) {
        if (csv == null || csv.isBlank()) return List.of();
        return Arrays.stream(csv.split(","))
                .map(String::trim)
                .filter(s -> !s.isEmpty())
                .map(Long::valueOf)
                .collect(Collectors.toList());
    }

    private DailyQuizSessionResponse toSessionResponse(DailyQuizSession session) {
        DailyQuizSessionResponse response = new DailyQuizSessionResponse();
        response.setSessionNumber(session.getSessionNumber());
        response.setCompleted(session.getCompleted());
        response.setCorrectCount(session.getCorrectCount());
        response.setTotalQuestions(QUESTIONS_PER_SESSION);
        response.setXpEarned(session.getXpEarned());
        response.setCompletedAt(session.getCompletedAt());

        if (Boolean.TRUE.equals(session.getCompleted())) {
            response.setQuestions(List.of());
        } else {
            List<Long> ids = parseQuestionIds(session.getQuestionIds());
            List<QuizQuestion> questions = quizQuestionRepository.findAllById(ids);
            Map<Long, QuizQuestion> byId = questions.stream().collect(Collectors.toMap(QuizQuestion::getId, q -> q));
            List<QuizQuestionResponse> ordered = ids.stream()
                    .map(byId::get)
                    .filter(java.util.Objects::nonNull)
                    .map(this::toQuestionResponse)
                    .collect(Collectors.toList());
            response.setQuestions(ordered);
        }

        return response;
    }
}
