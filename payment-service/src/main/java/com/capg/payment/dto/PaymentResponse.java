package com.capg.payment.dto;

import com.capg.payment.entity.PaymentStatus;
import lombok.Builder;
import lombok.Getter;

import java.time.Instant;

@Getter
@Builder
public class PaymentResponse {

    private Long id;
    private Long bookingId;
    private Double amount;
    private PaymentStatus status;
    private String transactionRef;
    private Instant createdAt;
}

