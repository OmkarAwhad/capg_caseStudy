package com.capg.payment.controller;

import com.capg.payment.dto.PaymentRequest;
import com.capg.payment.dto.PaymentResponse;
import com.capg.payment.service.PaymentProcessingService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/payments")
public class PaymentController {

    private final PaymentProcessingService paymentProcessingService;

    public PaymentController(PaymentProcessingService paymentProcessingService) {
        this.paymentProcessingService = paymentProcessingService;
    }

    @PostMapping
    public ResponseEntity<PaymentResponse> createPayment(@Valid @RequestBody PaymentRequest request) {
        return ResponseEntity.ok(paymentProcessingService.processPayment(request));
    }

    @GetMapping("/{bookingId}")
    public ResponseEntity<PaymentResponse> getByBooking(@PathVariable("bookingId") Long bookingId) {
        return ResponseEntity.ok(paymentProcessingService.getByBookingId(bookingId));
    }
}

