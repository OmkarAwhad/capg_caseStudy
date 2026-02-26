package com.capg.booking.service;

import com.capg.booking.client.IdentityClient;
import com.capg.booking.client.NotificationClient;
import com.capg.booking.client.PlanClient;
import com.capg.booking.dto.BookingRequest;
import com.capg.booking.entity.Booking;
import com.capg.booking.entity.BookingStatus;
import com.capg.booking.entity.PaymentStatus;
import com.capg.booking.repository.BookingRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;

import java.util.Collections;
import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class BookingServiceTest {

    private BookingRepository bookingRepository;
    private IdentityClient identityClient;
    private PlanClient planClient;
    private NotificationClient notificationClient;
    private BookingService bookingService;

    @BeforeEach
    void setUp() {
        bookingRepository = Mockito.mock(BookingRepository.class);
        identityClient = Mockito.mock(IdentityClient.class);
        planClient = Mockito.mock(PlanClient.class);
        notificationClient = Mockito.mock(NotificationClient.class);
        bookingService = new BookingService(bookingRepository, identityClient, planClient, notificationClient);
    }

    @Test
    void createBooking_shouldPersistAndReturnResponse() {
        BookingRequest request = new BookingRequest();
        request.setUserId(1L);
        request.setCarId(2L);
        request.setPlanId(3L);
        request.setAmount(150.0);

        when(identityClient.getUserById(1L)).thenReturn(Collections.emptyMap());
        Map<String, Object> plan = new HashMap<>();
        plan.put("basePrice", 100.0);
        when(planClient.getPlanById(3L)).thenReturn(plan);

        Booking saved = Booking.builder()
                .id(10L)
                .userId(request.getUserId())
                .carId(request.getCarId())
                .planId(request.getPlanId())
                .status(BookingStatus.PENDING)
                .paymentStatus(PaymentStatus.PENDING)
                .amount(request.getAmount())
                .build();

        when(bookingRepository.save(any(Booking.class))).thenReturn(saved);

        var response = bookingService.createBooking(request);

        assertNotNull(response);
        assertEquals(saved.getId(), response.getId());
        verify(bookingRepository).save(any(Booking.class));
        verify(notificationClient).sendNotification(any());
    }

    @Test
    void getBooking_shouldReturnResponse() {
        Booking booking = Booking.builder()
                .id(1L)
                .userId(1L)
                .carId(2L)
                .planId(3L)
                .status(BookingStatus.PENDING)
                .paymentStatus(PaymentStatus.PENDING)
                .amount(100.0)
                .build();
        when(bookingRepository.findById(1L)).thenReturn(Optional.of(booking));

        var response = bookingService.getBooking(1L);

        assertNotNull(response);
        assertEquals(booking.getId(), response.getId());
    }
}

