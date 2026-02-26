package com.capg.booking.dto;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.Setter;

import java.time.Instant;

@Getter
@Setter
public class BookingRequest {

    @NotNull
    private Long userId;

    @NotNull
    private Long carId;

    @NotNull
    private Long planId;

    private Long washerId;

    private Instant scheduledAt;

    @Min(0)
    private Double amount;
}

