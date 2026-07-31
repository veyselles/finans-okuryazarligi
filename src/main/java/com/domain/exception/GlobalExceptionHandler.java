package com.domain.exception;

import java.util.HashMap;
import java.util.Map;
import java.util.Locale;

import org.springframework.context.MessageSource;
import org.springframework.context.i18n.LocaleContextHolder;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

@RestControllerAdvice
public class GlobalExceptionHandler {

    private final MessageSource messageSource;

    public GlobalExceptionHandler(MessageSource messageSource) {
        this.messageSource = messageSource;
    }

    private String resolveMessage(BaseException ex, Locale locale, String fallback) {
        if (ex == null || ex.getCode() == null) {
            return fallback;
        }
        
        try {
            // Sadece Exception içinden gelen code'u kullanarak messages.properties'den veri çekmeye çalışıyoruz
            return messageSource.getMessage(ex.getCode(), ex.getArgs(), locale);
        } catch (Exception e) {
            // Eğer properties dosyasında bu code yoksa, konsola log bas ve fallback dön
            System.out.println("===== ÇEVİRİ BULUNAMADI =====");
            System.out.println("Aranan Key: " + ex.getCode());
            System.out.println("Kullanılan Dil: " + locale);
            System.out.println("=============================");
            return fallback;
        }
    }

    @ExceptionHandler(ResourceNotFoundException.class)
    public ResponseEntity<Map<String, String>> handleNotFound(ResourceNotFoundException ex) {
        Locale locale = LocaleContextHolder.getLocale();
        // Fallback değerini düzgün bir hata mesajı olarak veriyoruz (properties dosyası okunamazsa bu dönecek)
        String message = resolveMessage(ex, locale, "İstenen kaynak bulunamadı.");
        return buildResponse(message, HttpStatus.NOT_FOUND);
    }

    @ExceptionHandler(InvalidCredentialsException.class)
    public ResponseEntity<Map<String, String>> handleInvalidCredentials(InvalidCredentialsException ex) {
        Locale locale = LocaleContextHolder.getLocale();
        String message = resolveMessage(ex, locale, "Geçersiz kimlik bilgileri.");
        return buildResponse(message, HttpStatus.UNAUTHORIZED);
    }

    @ExceptionHandler(DuplicateResourceException.class)
    public ResponseEntity<Map<String, String>> handleDuplicate(DuplicateResourceException ex) {
        Locale locale = LocaleContextHolder.getLocale();
        String message = resolveMessage(ex, locale, "Bu kayıt zaten mevcut.");
        return buildResponse(message, HttpStatus.CONFLICT);
    }

    @ExceptionHandler(InvalidRequestException.class)
    public ResponseEntity<Map<String, String>> handleInvalidRequest(InvalidRequestException ex) {
        Locale locale = LocaleContextHolder.getLocale();
        String message = resolveMessage(ex, locale, "Geçersiz istek.");
        return buildResponse(message, HttpStatus.BAD_REQUEST);
    }

    @ExceptionHandler(BaseException.class)
    public ResponseEntity<Map<String, String>> handleBaseException(BaseException ex) {
        Locale locale = LocaleContextHolder.getLocale();
        String message = resolveMessage(ex, locale, ex.getMessage());
        return buildResponse(message, HttpStatus.BAD_REQUEST);
    }

    @ExceptionHandler(Exception.class)
    public ResponseEntity<Map<String, String>> handleAllExceptions(Exception ex) {
        ex.printStackTrace();
        Locale locale = LocaleContextHolder.getLocale();
        // BaseException dışındaki sistem hataları için doğrudan properties içinden çekmeyi deniyoruz
        String message;
        try {
            message = messageSource.getMessage("system.error", null, locale);
        } catch (Exception e) {
            message = "Beklenmeyen bir sistem hatası oluştu.";
        }
        return buildResponse(message, HttpStatus.INTERNAL_SERVER_ERROR);
    }

    private ResponseEntity<Map<String, String>> buildResponse(String message, HttpStatus status) {
        Map<String, String> errorResponse = new HashMap<>();
        errorResponse.put("message", message);
        return new ResponseEntity<>(errorResponse, status);
    }
}