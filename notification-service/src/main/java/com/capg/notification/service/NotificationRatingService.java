package com.capg.notification.service;

import com.capg.notification.dto.RatingRequest;
import com.capg.notification.entity.Notification;
import com.capg.notification.entity.Rating;
import com.capg.notification.repository.NotificationRepository;
import com.capg.notification.repository.RatingRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class NotificationRatingService {

    private static final Logger log = LoggerFactory.getLogger(NotificationRatingService.class);

    private final NotificationRepository notificationRepository;
    private final RatingRepository ratingRepository;

    public NotificationRatingService(NotificationRepository notificationRepository,
                                     RatingRepository ratingRepository) {
        this.notificationRepository = notificationRepository;
        this.ratingRepository = ratingRepository;
    }

    @Transactional
    public void sendNotification(Long userId, String message, String type) {
        Notification notification = Notification.builder()
                .userId(userId)
                .message(message)
                .type(type)
                .readFlag(false)
                .build();
        notificationRepository.save(notification);
        log.info("Stored notification for user {}", userId);
    }

    @Transactional(readOnly = true)
    public List<Notification> getNotificationsForUser(Long userId) {
        return notificationRepository.findByUserId(userId);
    }

    @Transactional
    public Rating createRating(RatingRequest request) {
        Rating rating = Rating.builder()
                .bookingId(request.getBookingId())
                .washerId(request.getWasherId())
                .customerId(request.getCustomerId())
                .score(request.getScore())
                .comment(request.getComment())
                .build();
        Rating saved = ratingRepository.save(rating);
        log.info("Stored rating {} for washer {}", saved.getId(), saved.getWasherId());
        return saved;
    }

    @Transactional(readOnly = true)
    public List<Rating> getRatingsForWasher(Long washerId) {
        return ratingRepository.findByWasherId(washerId);
    }
}

