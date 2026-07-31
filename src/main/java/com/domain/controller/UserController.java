package com.domain.controller;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.domain.model.dto.Auth.LoginRequest;
import com.domain.model.dto.Auth.RegisterRequest;
import com.domain.model.dto.User.UserResponse;
import com.domain.service.UserService;

import lombok.RequiredArgsConstructor;

// Bu sınıf HTTP isteklerini karşılayan REST Controller'dır.
// @RestController: Spring MVC'ye bu sınıfın JSON yanıt veren API uç noktaları olduğunu söyler.
// @RequestMapping: bu controller içindeki tüm endpoint'lerin temel yolunu belirler.
// @RequiredArgsConstructor: Lombok, final alanlar için bir kurucu oluşturur ve
// Spring bu sayede bağımlılıkları otomatik olarak injectable eder.
@RestController
@RequestMapping("/api/users")
@RequiredArgsConstructor
public class UserController {

    private final UserService userService;

   
    @PostMapping("/register")
    public ResponseEntity<String> register(@RequestBody RegisterRequest request) {
        userService.registerUser(request);
        return ResponseEntity.ok("Kayıt başarılı! Hoş geldin, " + request.getFirstName());
    }

    
    @PostMapping("/login")
    public ResponseEntity<?> login(@RequestBody LoginRequest request) {
        return ResponseEntity.ok(userService.login(request));
    }

    @GetMapping("/{id}")
    public ResponseEntity<UserResponse> getUser(@PathVariable Long id) {
        return ResponseEntity.ok(userService.getUserResponseById(id));
    }

    @PostMapping("/{id}/add-xp")
    public ResponseEntity<UserResponse> addXp(@PathVariable Long id, @org.springframework.web.bind.annotation.RequestParam Integer xpPoints) {
        userService.addXpToUser(id, xpPoints);
        return ResponseEntity.ok(userService.getUserResponseById(id));
    }
}
