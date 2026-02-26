package com.capg.booking.dto;

import com.capg.booking.entity.BookingStatus;
import com.capg.booking.entity.PaymentStatus;
import lombok.Builder;
import lombok.Getter;

import java.time.Instant;

@Getter
@Builder
public class BookingResponse {

    private Long id;
    private Long userId;
    private Long carId;
    private Long planId;
    private Long washerId;
    private Instant scheduledAt;
    private BookingStatus status;
    private PaymentStatus paymentStatus;
    private Double amount;
}

