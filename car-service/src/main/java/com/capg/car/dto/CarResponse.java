package com.capg.car.dto;

import lombok.Builder;
import lombok.Getter;

@Getter
@Builder
public class CarResponse {

    private Long id;
    private Long userId;
    private String make;
    private String model;
    private String plateNumber;
    private boolean active;
}

