package com.capg.car.service;

import com.capg.car.dto.CarRequest;
import com.capg.car.dto.CarResponse;
import com.capg.car.entity.Car;
import com.capg.car.exception.ResourceNotFoundException;
import com.capg.car.repository.CarRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
public class CarService {

    private static final Logger log = LoggerFactory.getLogger(CarService.class);

    private final CarRepository carRepository;

    public CarService(CarRepository carRepository) {
        this.carRepository = carRepository;
    }

    @Transactional
    public CarResponse createCar(CarRequest request) {
        log.info("Creating car for user {}", request.getUserId());
        Car car = Car.builder()
                .userId(request.getUserId())
                .make(request.getMake())
                .model(request.getModel())
                .plateNumber(request.getPlateNumber())
                .active(true)
                .build();
        Car saved = carRepository.save(car);
        return toResponse(saved);
    }

    @Transactional(readOnly = true)
    public List<CarResponse> getCarsByUser(Long userId) {
        return carRepository.findByUserId(userId).stream()
                .map(this::toResponse)
                .collect(Collectors.toList());
    }

    @Transactional
    public CarResponse updateCar(Long id, CarRequest request) {
        Car car = carRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Car not found with id " + id));
        log.info("Updating car {}", id);
        car.setMake(request.getMake());
        car.setModel(request.getModel());
        car.setPlateNumber(request.getPlateNumber());
        Car saved = carRepository.save(car);
        return toResponse(saved);
    }

    @Transactional
    public void deleteCar(Long id) {
        Car car = carRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Car not found with id " + id));
        log.info("Deactivating car {}", id);
        car.setActive(false);
        carRepository.save(car);
    }

    private CarResponse toResponse(Car car) {
        return CarResponse.builder()
                .id(car.getId())
                .userId(car.getUserId())
                .make(car.getMake())
                .model(car.getModel())
                .plateNumber(car.getPlateNumber())
                .active(car.isActive())
                .build();
    }
}

