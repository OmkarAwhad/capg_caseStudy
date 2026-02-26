package com.capg.booking.controller;

import com.capg.booking.service.BookingService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/internal/bookings")
public class InternalBookingController {

    private final BookingService bookingService;

    public InternalBookingController(BookingService bookingService) {
        this.bookingService = bookingService;
    }

    @PostMapping("/{id}/payment-success")
    public ResponseEntity<Void> markPaymentSuccess(@PathVariable("id") Long bookingId) {
        bookingService.markPaymentSuccess(bookingId);
        return ResponseEntity.noContent().build();
    }
}

