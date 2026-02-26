package com.capg.notification.controller;

import com.capg.notification.dto.RatingRequest;
import com.capg.notification.entity.Notification;
import com.capg.notification.entity.Rating;
import com.capg.notification.service.NotificationRatingService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping
public class NotificationController {

    private final NotificationRatingService notificationRatingService;

    public NotificationController(NotificationRatingService notificationRatingService) {
        this.notificationRatingService = notificationRatingService;
    }

    @GetMapping("/notifications/user/{userId}")
    public ResponseEntity<List<Notification>> getNotifications(@PathVariable("userId") Long userId) {
        return ResponseEntity.ok(notificationRatingService.getNotificationsForUser(userId));
    }

    @PostMapping("/ratings")
    public ResponseEntity<Rating> createRating(@Valid @RequestBody RatingRequest request) {
        return ResponseEntity.ok(notificationRatingService.createRating(request));
    }

    @GetMapping("/ratings/washer/{washerId}")
    public ResponseEntity<List<Rating>> getRatingsForWasher(@PathVariable("washerId") Long washerId) {
        return ResponseEntity.ok(notificationRatingService.getRatingsForWasher(washerId));
    }

    @PostMapping("/internal/notifications")
    public ResponseEntity<Void> createNotificationInternal(@RequestBody Map<String, Object> payload) {
        Long userId = payload.get("userId") != null ? ((Number) payload.get("userId")).longValue() : null;
        String message = (String) payload.getOrDefault("message", "Notification");
        String type = (String) payload.getOrDefault("type", "GENERIC");
        notificationRatingService.sendNotification(userId, message, type);
        return ResponseEntity.noContent().build();
    }
}

