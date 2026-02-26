package com.capg.payment.client;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PathVariable;

@FeignClient(name = "booking-service", path = "/internal/bookings")
public interface BookingClient {

    @PostMapping("/{id}/payment-success")
    void markPaymentSuccess(@PathVariable("id") Long bookingId);
}

