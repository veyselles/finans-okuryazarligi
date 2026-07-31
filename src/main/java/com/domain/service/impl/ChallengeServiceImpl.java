package com.domain.service.impl;

import com.domain.exception.DuplicateResourceException;
import com.domain.exception.InvalidRequestException;
import com.domain.exception.ResourceNotFoundException;
import com.domain.model.dto.Challenge.ChallengeProgressResponse;
import com.domain.model.dto.Challenge.ChallengeResponse;
import com.domain.model.dto.UserChallenge.UserChallengeResponse;
import com.domain.model.entities.Challenge;
import com.domain.model.entities.Transaction;
import com.domain.model.entities.User;
import com.domain.model.entities.UserChallenge;
import com.domain.model.entities.UserQuizResult;
import com.domain.model.enums.ChallengeCriteriaType;
import com.domain.model.enums.ChallengeStatus;
import com.domain.model.enums.CurrencyCode;
import com.domain.model.enums.FriendStatus;
import com.domain.model.enums.TransactionType;
import com.domain.repository.ChallengeRepository;
import com.domain.repository.TransactionRepository;
import com.domain.repository.UserChallengeRepository;
import com.domain.repository.UserFriendRepository;
import com.domain.repository.UserQuizResultRepository;

import com.domain.service.ChallengeService;
import com.domain.service.UserService;
import com.domain.service.WalletService;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
public class ChallengeServiceImpl implements ChallengeService {

    private final ChallengeRepository challengeRepository;
    private final UserChallengeRepository userChallengeRepository;
    private final TransactionRepository transactionRepository;
    private final UserFriendRepository userFriendRepository;
    private final UserQuizResultRepository userQuizResultRepository;


    // Diğer mutfaklardan gelen şefler
    private final UserService userService;
    private final WalletService walletService;

    @Override
    @Transactional
    public void acceptChallenge(Long userId, Long challengeId) {
        User user = userService.getUserById(userId);
        Challenge challenge = challengeRepository.findById(challengeId)
                .orElseThrow(() -> new ResourceNotFoundException("challenge.not.found", challengeId));

        boolean alreadyAccepted = userChallengeRepository.existsByUserAndChallenge(user, challenge);
        if (alreadyAccepted) {
        throw new DuplicateResourceException("challenge.already_accepted");
        }

        UserChallenge userChallenge = new UserChallenge();
        userChallenge.setUser(user);
        userChallenge.setChallenge(challenge);
        userChallenge.setStatus(ChallengeStatus.ACCEPTED);
        userChallenge.setAcceptedAt(LocalDateTime.now());

        userChallengeRepository.save(userChallenge);
    }

    @Override
    @Transactional
    public void completeChallenge(Long userId, Long challengeId) {
        User user = userService.getUserById(userId);
        Challenge challenge = challengeRepository.findById(challengeId)
                .orElseThrow(() -> new ResourceNotFoundException("challenge.not.found", challengeId));

        UserChallenge userChallenge = userChallengeRepository.findByUserAndChallenge(user, challenge)
                .orElseThrow(() -> new ResourceNotFoundException("challenge.not.accepted_or_not_found", challengeId));

        if (userChallenge.getStatus() == ChallengeStatus.COMPLETED) {
            throw new DuplicateResourceException("challenge.already_completed");
        }

   
        ChallengeProgressResponse progress = computeProgress(user, challenge);
        if (!progress.isCompleted()) {
            throw new InvalidRequestException(
                    "challenge.requirements_not_met",
                    formatValue(progress.getCurrentValue()),
                    formatValue(progress.getTargetValue()));
        }

        userChallenge.setStatus(ChallengeStatus.COMPLETED);
        userChallenge.setCompletedAt(LocalDateTime.now());
        userChallengeRepository.save(userChallenge);

        if (challenge.getRewardXp() != null && challenge.getRewardXp() > 0) {
            userService.addXpToUser(userId, challenge.getRewardXp());
        }

        if (challenge.getRewardAmount() != null && challenge.getRewardAmount().signum() > 0) {
            walletService.addBalance(userId, CurrencyCode.TRY, challenge.getRewardAmount());
        }
    }

    @Override
    public ChallengeProgressResponse getChallengeProgress(Long userId, Long challengeId) {
        User user = userService.getUserById(userId);
        Challenge challenge = challengeRepository.findById(challengeId)
                .orElseThrow(() -> new ResourceNotFoundException("challenge.not.found", challengeId));
        return computeProgress(user, challenge);
    }

    private String formatValue(BigDecimal value) {
        return value == null ? "0" : value.stripTrailingZeros().toPlainString();
    }

   
    private ChallengeProgressResponse computeProgress(User user, Challenge challenge) {
        ChallengeCriteriaType criteriaType = challenge.getCriteriaType();
        if (criteriaType == null) {
            criteriaType = ChallengeCriteriaType.NONE;
        }
        BigDecimal target = challenge.getTargetValue();

        BigDecimal current;
        boolean completed;

        switch (criteriaType) {
            case FIRST_PURCHASE -> {
                boolean hasPurchase = transactionRepository.findByUser(user).stream()
                        .anyMatch(tx -> tx.getTransactionType() == TransactionType.BUY);
                current = BigDecimal.valueOf(hasPurchase ? 1 : 0);
                target = target != null ? target : BigDecimal.ONE;
                completed = hasPurchase;
            }
            case DISTINCT_INSTRUMENT_TYPES -> {
                long distinctTypes = transactionRepository.findByUser(user).stream()
                        .filter(tx -> tx.getTransactionType() == TransactionType.BUY)
                        .map(Transaction::getInstrument)
                        .filter(java.util.Objects::nonNull)
                        .map(instrument -> instrument.getInstrumentType())
                        .distinct()
                        .count();
                current = BigDecimal.valueOf(distinctTypes);
                target = target != null ? target : BigDecimal.valueOf(2);
                completed = current.compareTo(target) >= 0;
            }
            case MONTHLY_EARNINGS -> {
                LocalDateTime monthStart = LocalDateTime.now()
                        .withDayOfMonth(1).withHour(0).withMinute(0).withSecond(0).withNano(0);
                BigDecimal monthlySales = transactionRepository.findByUser(user).stream()
                        .filter(tx -> tx.getTransactionType() == TransactionType.SELL)
                        .filter(tx -> tx.getTransactionDate() != null && !tx.getTransactionDate().isBefore(monthStart))
                        .map(Transaction::getTotalAmount)
                        .filter(java.util.Objects::nonNull)
                        .reduce(BigDecimal.ZERO, BigDecimal::add);
                current = monthlySales;
                target = target != null ? target : BigDecimal.valueOf(10000);
                completed = current.compareTo(target) >= 0;
            }
            case FRIEND_INVITES -> {
                long acceptedFriends = userFriendRepository.findByUserId(user.getId()).stream()
                        .filter(uf -> uf.getStatus() == FriendStatus.ACCEPTED)
                        .count();
                current = BigDecimal.valueOf(acceptedFriends);
                target = target != null ? target : BigDecimal.ONE;
                completed = current.compareTo(target) >= 0;
            }
            case QUIZ_CATEGORIES_COMPLETED -> {
                long distinctCategories = userQuizResultRepository.findAll().stream()
                        .filter(result -> result.getUser() != null && result.getUser().getId().equals(user.getId()))
                        .filter(result -> result.getScorePercentage() != null
                                && result.getScorePercentage().compareTo(BigDecimal.valueOf(50)) >= 0)
                        .map(UserQuizResult::getQuiz)
                        .filter(java.util.Objects::nonNull)
                        .map(quiz -> quiz.getCategory())
                        .filter(java.util.Objects::nonNull)
                        .distinct()
                        .count();
                current = BigDecimal.valueOf(distinctCategories);
                target = target != null ? target : BigDecimal.valueOf(2);
                completed = current.compareTo(target) >= 0;
            }
            default -> {
                current = BigDecimal.ZERO;
                target = target != null ? target : BigDecimal.ZERO;
                completed = true;
            }
        }

        return new ChallengeProgressResponse(challenge.getId(), criteriaType, current, target, completed);
    }

    @Override
    public List<ChallengeResponse> getAllChallenges() {
        return challengeRepository.findAll()
                .stream()
                .map(c -> {
                    ChallengeResponse response = new ChallengeResponse();
                    response.setId(c.getId());
                    response.setTitle(c.getTitle());
                    response.setDescription(c.getDescription());
                    response.setDifficulty(c.getDifficulty());
                    response.setRewardAmount(c.getRewardAmount());
                    response.setRewardXp(c.getRewardXp());
                    response.setStartAt(c.getStartAt());
                    response.setEndAt(c.getEndAt());
                    response.setCreatorId(c.getCreatorId());
                    response.setCriteriaType(c.getCriteriaType());
                    response.setTargetValue(c.getTargetValue());
                    return response;
                })
                .toList();
    }

    @Override
    @Transactional
    public com.domain.model.dto.Challenge.ChallengeResponse createChallenge(com.domain.model.dto.Challenge.ChallengeRequest request) {
        Challenge challenge = new Challenge();
        challenge.setTitle(request.getTitle());
        challenge.setDescription(request.getDescription());
        challenge.setDifficulty(request.getDifficulty());
        challenge.setRewardAmount(request.getRewardAmount());
        challenge.setRewardXp(request.getRewardXp());
        challenge.setStartAt(request.getStartAt());
        challenge.setEndAt(request.getEndAt());
        challenge.setCriteriaType(request.getCriteriaType() != null ? request.getCriteriaType() : com.domain.model.enums.ChallengeCriteriaType.NONE);
        challenge.setTargetValue(request.getTargetValue());

        if (request.getCreatorId() != null) {
            challenge.setCreatorId(request.getCreatorId());
        }

        Challenge saved = challengeRepository.save(challenge);

        com.domain.model.dto.Challenge.ChallengeResponse resp = new com.domain.model.dto.Challenge.ChallengeResponse();
        resp.setId(saved.getId());
        resp.setTitle(saved.getTitle());
        resp.setDescription(saved.getDescription());
        resp.setDifficulty(saved.getDifficulty());
        resp.setRewardAmount(saved.getRewardAmount());
        resp.setRewardXp(saved.getRewardXp());
        resp.setStartAt(saved.getStartAt());
        resp.setEndAt(saved.getEndAt());
        resp.setCreatorId(saved.getCreatorId());
        resp.setCriteriaType(saved.getCriteriaType());
        resp.setTargetValue(saved.getTargetValue());

        return resp;
    }

    @Override
    public List<UserChallengeResponse> getUserChallenges(Long userId) {
        User user = userService.getUserById(userId);
        return userChallengeRepository.findByUser(user)
                .stream()
                .map(uc -> {
                    UserChallengeResponse response = new UserChallengeResponse();
                    response.setUserId(uc.getUser().getId());
                    response.setChallengeId(uc.getChallenge().getId());
                    response.setStatus(uc.getStatus());
                    response.setAcceptedAt(uc.getAcceptedAt());
                    response.setCompletedAt(uc.getCompletedAt());
                    return response;
                })
                .toList();
    }
}