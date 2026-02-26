package com.capg.payment.service;

import com.capg.payment.client.BookingClient;
import com.capg.payment.client.NotificationClient;
import com.capg.payment.dto.PaymentRequest;
import com.capg.payment.entity.Payment;
import com.capg.payment.entity.PaymentStatus;
import com.capg.payment.repository.PaymentRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class PaymentProcessingServiceTest {

    private PaymentRepository paymentRepository;
    private BookingClient bookingClient;
    private NotificationClient notificationClient;
    private PaymentProcessingService paymentProcessingService;

    @BeforeEach
    void setUp() {
        paymentRepository = Mockito.mock(PaymentRepository.class);
        bookingClient = Mockito.mock(BookingClient.class);
        notificationClient = Mockito.mock(NotificationClient.class);
        paymentProcessingService = new PaymentProcessingService(paymentRepository, bookingClient, notificationClient);
    }

    @Test
    void processPayment_shouldPersistAndNotify() {
        PaymentRequest request = new PaymentRequest();
        request.setBookingId(1L);
        request.setAmount(200.0);

        Payment saved = Payment.builder()
                .id(10L)
                .bookingId(request.getBookingId())
                .amount(request.getAmount())
                .status(PaymentStatus.SUCCESS)
                .transactionRef("tx-123")
                .build();

        when(paymentRepository.save(any(Payment.class))).thenReturn(saved);

        var response = paymentProcessingService.processPayment(request);

        assertNotNull(response);
        assertEquals(saved.getId(), response.getId());
        verify(bookingClient).markPaymentSuccess(saved.getBookingId());
        verify(notificationClient).sendNotification(any());
    }

    @Test
    void getByBookingId_shouldReturnPayment() {
        Payment payment = Payment.builder()
                .id(1L)
                .bookingId(1L)
                .amount(100.0)
                .status(PaymentStatus.SUCCESS)
                .transactionRef("tx-1")
                .build();
        when(paymentRepository.findByBookingId(1L)).thenReturn(Optional.of(payment));

        var response = paymentProcessingService.getByBookingId(1L);

        assertEquals(payment.getId(), response.getId());
    }
}

