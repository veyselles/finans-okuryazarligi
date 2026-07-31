package com.domain.service;

import com.domain.model.dto.Notification.NotificationResponse;

import java.util.List;

public interface NotificationService {
    void notifyUser(Long userId, String title, String message);

    List<NotificationResponse> getNotifications(Long userId);

    long getUnreadCount(Long userId);

    void markAsRead(Long userId, Long notificationId);

    void markAllAsRead(Long userId);
}
