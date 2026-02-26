package com.capg.plan.dto;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDate;

@Getter
@Setter
public class PromoCodeRequest {

    @NotBlank
    @Size(min = 3, max = 30)
    private String code;

    @Min(1)
    @Max(100)
    private Integer discountPercent;

    private LocalDate validFrom;

    private LocalDate validTo;
}

