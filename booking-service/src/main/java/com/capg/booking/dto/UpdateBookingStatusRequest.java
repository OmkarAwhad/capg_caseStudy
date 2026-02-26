package com.capg.booking.dto;

import com.capg.booking.entity.BookingStatus;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class UpdateBookingStatusRequest {

    @NotNull
    private BookingStatus status;
}

