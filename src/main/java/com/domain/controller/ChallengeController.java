package com.domain.controller;

import com.domain.service.ChallengeService;
import com.domain.model.dto.Challenge.ChallengeRequest;
import lombok.RequiredArgsConstructor;
import org.springframework.context.MessageSource;
import org.springframework.context.i18n.LocaleContextHolder; // EKLENDİ
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Locale; // EKLENDİ

@RestController
@RequestMapping("/api/challenges")
@RequiredArgsConstructor // Constructor kalabalığını temizler
public class ChallengeController {

    private final ChallengeService challengeService;
    private final MessageSource messageSource;

    // Kullanıcının bir görevi kabul etmesi
    @PostMapping("/{challengeId}/accept")
    public ResponseEntity<String> acceptChallenge(
            @PathVariable Long challengeId, 
            @RequestParam Long userId) { 
        
        challengeService.acceptChallenge(userId, challengeId);
        Locale locale = LocaleContextHolder.getLocale();
        String message = messageSource.getMessage("challenge.accept.success", null, locale);
        return ResponseEntity.ok(message);
    }

    // Kullanıcının kabul ettiği bir görevi tamamlaması (ödül burada dağıtılır)
    @PostMapping("/{challengeId}/complete")
    public ResponseEntity<String> completeChallenge(
            @PathVariable Long challengeId,
            @RequestParam Long userId) {

        challengeService.completeChallenge(userId, challengeId);
        Locale locale = LocaleContextHolder.getLocale();
        String message = messageSource.getMessage("challenge.complete.success", null, locale);
        return ResponseEntity.ok(message);
    }

    @GetMapping
    public ResponseEntity<?> getAllChallenges() {
        return ResponseEntity.ok(challengeService.getAllChallenges());
    }

    
    @PostMapping
    public ResponseEntity<?> createChallenge(@RequestBody ChallengeRequest request, @RequestParam(required = false) Long creatorId) {
        if (request.getCreatorId() == null && creatorId != null) {
            request.setCreatorId(creatorId);
        }
        return ResponseEntity.ok(challengeService.createChallenge(request));
    }

    @GetMapping("/mine")
    public ResponseEntity<?> getMyChallenges(@RequestParam Long userId) {
        return ResponseEntity.ok(challengeService.getUserChallenges(userId));
    }

    // Kullanıcının bir görevin otomatik doğrulama şartını ne kadar sağladığını döner
    @GetMapping("/{challengeId}/progress")
    public ResponseEntity<?> getChallengeProgress(
            @PathVariable Long challengeId,
            @RequestParam Long userId) {
        return ResponseEntity.ok(challengeService.getChallengeProgress(userId, challengeId));
    }
}