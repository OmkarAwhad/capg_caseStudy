package com.capg.booking.service;

import com.capg.booking.client.IdentityClient;
import com.capg.booking.client.NotificationClient;
import com.capg.booking.client.PlanClient;
import com.capg.booking.dto.BookingRequest;
import com.capg.booking.dto.BookingResponse;
import com.capg.booking.dto.UpdateBookingStatusRequest;
import com.capg.booking.entity.Booking;
import com.capg.booking.entity.BookingStatus;
import com.capg.booking.entity.PaymentStatus;
import com.capg.booking.exception.ResourceNotFoundException;
import com.capg.booking.repository.BookingRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
public class BookingService {

    private static final Logger log = LoggerFactory.getLogger(BookingService.class);

    private final BookingRepository bookingRepository;
    private final IdentityClient identityClient;
    private final PlanClient planClient;
    private final NotificationClient notificationClient;

    public BookingService(BookingRepository bookingRepository,
                          IdentityClient identityClient,
                          PlanClient planClient,
                          NotificationClient notificationClient) {
        this.bookingRepository = bookingRepository;
        this.identityClient = identityClient;
        this.planClient = planClient;
        this.notificationClient = notificationClient;
    }

    @Transactional
    public BookingResponse createBooking(BookingRequest request) {
        identityClient.getUserById(request.getUserId());
        Map<String, Object> plan = planClient.getPlanById(request.getPlanId());
        Double planPrice = plan.get("basePrice") != null ? ((Number) plan.get("basePrice")).doubleValue() : 0.0;
        double amount = request.getAmount() != null ? request.getAmount() : planPrice;

        Booking booking = Booking.builder()
                .userId(request.getUserId())
                .carId(request.getCarId())
                .planId(request.getPlanId())
                .washerId(request.getWasherId())
                .scheduledAt(request.getScheduledAt())
                .status(BookingStatus.PENDING)
                .paymentStatus(PaymentStatus.PENDING)
                .amount(amount)
                .build();
        Booking saved = bookingRepository.save(booking);
        log.info("Created booking {}", saved.getId());

        sendNotification(saved.getUserId(), "Booking created with id " + saved.getId());

        return toResponse(saved);
    }

    @Transactional(readOnly = true)
    public BookingResponse getBooking(Long id) {
        Booking booking = bookingRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Booking not found with id " + id));
        return toResponse(booking);
    }

    @Transactional(readOnly = true)
    public List<BookingResponse> getBookingsForUser(Long userId) {
        return bookingRepository.findByUserId(userId).stream()
                .map(this::toResponse)
                .collect(Collectors.toList());
    }

    @Transactional
    public BookingResponse updateStatus(Long id, UpdateBookingStatusRequest request) {
        Booking booking = bookingRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Booking not found with id " + id));
        booking.setStatus(request.getStatus());
        Booking saved = bookingRepository.save(booking);
        log.info("Updated status for booking {} to {}", id, request.getStatus());
        sendNotification(saved.getUserId(), "Booking status updated to " + saved.getStatus());
        return toResponse(saved);
    }

    @Transactional
    public BookingResponse cancelBooking(Long id) {
        Booking booking = bookingRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Booking not found with id " + id));
        booking.setStatus(BookingStatus.CANCELLED);
        Booking saved = bookingRepository.save(booking);
        log.info("Cancelled booking {}", id);
        sendNotification(saved.getUserId(), "Booking cancelled");
        return toResponse(saved);
    }

    @Transactional
    public void markPaymentSuccess(Long bookingId) {
        Booking booking = bookingRepository.findById(bookingId)
                .orElseThrow(() -> new ResourceNotFoundException("Booking not found with id " + bookingId));
        booking.setPaymentStatus(PaymentStatus.PAID);
        bookingRepository.save(booking);
        sendNotification(booking.getUserId(), "Payment successful for booking " + bookingId);
    }

    private void sendNotification(Long userId, String message) {
        Map<String, Object> payload = new HashMap<>();
        payload.put("userId", userId);
        payload.put("message", message);
        notificationClient.sendNotification(payload);
    }

    private BookingResponse toResponse(Booking booking) {
        return BookingResponse.builder()
                .id(booking.getId())
                .userId(booking.getUserId())
                .carId(booking.getCarId())
                .planId(booking.getPlanId())
                .washerId(booking.getWasherId())
                .scheduledAt(booking.getScheduledAt())
                .status(booking.getStatus())
                .paymentStatus(booking.getPaymentStatus())
                .amount(booking.getAmount())
                .build();
    }
}

