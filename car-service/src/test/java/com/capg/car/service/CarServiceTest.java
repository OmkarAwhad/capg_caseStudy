package com.capg.car.service;

import com.capg.car.dto.CarRequest;
import com.capg.car.entity.Car;
import com.capg.car.repository.CarRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;

import java.util.Collections;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class CarServiceTest {

    private CarRepository carRepository;
    private CarService carService;

    @BeforeEach
    void setUp() {
        carRepository = Mockito.mock(CarRepository.class);
        carService = new CarService(carRepository);
    }

    @Test
    void createCar_shouldPersistAndReturnResponse() {
        CarRequest request = new CarRequest();
        request.setUserId(1L);
        request.setMake("Honda");
        request.setModel("Civic");
        request.setPlateNumber("ABC123");

        Car saved = Car.builder()
                .id(10L)
                .userId(request.getUserId())
                .make(request.getMake())
                .model(request.getModel())
                .plateNumber(request.getPlateNumber())
                .active(true)
                .build();

        when(carRepository.save(any(Car.class))).thenReturn(saved);

        var response = carService.createCar(request);

        assertNotNull(response);
        assertEquals(saved.getId(), response.getId());
        verify(carRepository).save(any(Car.class));
    }

    @Test
    void getCarsByUser_shouldReturnList() {
        Car car = Car.builder()
                .id(1L)
                .userId(1L)
                .make("Honda")
                .model("Civic")
                .plateNumber("ABC123")
                .active(true)
                .build();

        when(carRepository.findByUserId(1L)).thenReturn(Collections.singletonList(car));

        var list = carService.getCarsByUser(1L);

        assertEquals(1, list.size());
        assertEquals(car.getId(), list.get(0).getId());
    }
}

