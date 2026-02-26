package com.capg.car.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class CarRequest {

    @NotNull
    private Long userId;

    @NotBlank
    @Size(min = 2, max = 50)
    private String make;

    @NotBlank
    @Size(min = 1, max = 50)
    private String model;

    @NotBlank
    @Size(min = 2, max = 20)
    private String plateNumber;
}

