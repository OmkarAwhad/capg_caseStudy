package com.capg.plan.dto;

import lombok.Builder;
import lombok.Getter;

@Getter
@Builder
public class ServicePlanResponse {

    private Long id;
    private String name;
    private String description;
    private Double basePrice;
    private boolean active;
}

