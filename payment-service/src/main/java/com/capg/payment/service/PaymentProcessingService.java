package com.capg.payment.service;

import com.capg.payment.client.BookingClient;
import com.capg.payment.client.NotificationClient;
import com.capg.payment.dto.PaymentRequest;
import com.capg.payment.dto.PaymentResponse;
import com.capg.payment.entity.Payment;
import com.capg.payment.entity.PaymentStatus;
import com.capg.payment.repository.PaymentRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

@Service
public class PaymentProcessingService {

    private static final Logger log = LoggerFactory.getLogger(PaymentProcessingService.class);

    private final PaymentRepository paymentRepository;
    private final BookingClient bookingClient;
    private final NotificationClient notificationClient;

    public PaymentProcessingService(PaymentRepository paymentRepository,
                                    BookingClient bookingClient,
                                    NotificationClient notificationClient) {
        this.paymentRepository = paymentRepository;
        this.bookingClient = bookingClient;
        this.notificationClient = notificationClient;
    }

    @Transactional
    public PaymentResponse processPayment(PaymentRequest request) {
        Payment payment = Payment.builder()
                .bookingId(request.getBookingId())
                .amount(request.getAmount())
                .status(PaymentStatus.SUCCESS)
                .transactionRef(UUID.randomUUID().toString())
                .build();

        Payment saved = paymentRepository.save(payment);
        log.info("Processed payment {} for booking {}", saved.getId(), saved.getBookingId());

        bookingClient.markPaymentSuccess(saved.getBookingId());

        Map<String, Object> payload = new HashMap<>();
        payload.put("userId", null);
        payload.put("message", "Payment successful for booking " + saved.getBookingId());
        notificationClient.sendNotification(payload);

        return toResponse(saved);
    }

    @Transactional(readOnly = true)
    public PaymentResponse getByBookingId(Long bookingId) {
        Payment payment = paymentRepository.findByBookingId(bookingId)
                .orElseThrow(() -> new IllegalArgumentException("Payment not found for booking " + bookingId));
        return toResponse(payment);
    }

    private PaymentResponse toResponse(Payment payment) {
        return PaymentResponse.builder()
                .id(payment.getId())
                .bookingId(payment.getBookingId())
                .amount(payment.getAmount())
                .status(payment.getStatus())
                .transactionRef(payment.getTransactionRef())
                .createdAt(payment.getCreatedAt())
                .build();
    }
}

