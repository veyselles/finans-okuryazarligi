package com.domain.controller;

import com.domain.model.dto.Notification.NotificationResponse;
import com.domain.service.NotificationService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/notifications")
@RequiredArgsConstructor
public class NotificationController {

    private final NotificationService notificationService;

    // GET /api/notifications?userId=
    @GetMapping
    public ResponseEntity<List<NotificationResponse>> getNotifications(@RequestParam Long userId) {
        return ResponseEntity.ok(notificationService.getNotifications(userId));
    }

    // GET /api/notifications/unread-count?userId=
    @GetMapping("/unread-count")
    public ResponseEntity<Map<String, Long>> getUnreadCount(@RequestParam Long userId) {
        return ResponseEntity.ok(Map.of("count", notificationService.getUnreadCount(userId)));
    }

    // PUT /api/notifications/{id}/read?userId=
    @PutMapping("/{id}/read")
    public ResponseEntity<String> markAsRead(@PathVariable Long id, @RequestParam Long userId) {
        notificationService.markAsRead(userId, id);
        return ResponseEntity.ok("Notification marked as read");
    }

    // PUT /api/notifications/read-all?userId=
    @PutMapping("/read-all")
    public ResponseEntity<String> markAllAsRead(@RequestParam Long userId) {
        notificationService.markAllAsRead(userId);
        return ResponseEntity.ok("All notifications marked as read");
    }
}
