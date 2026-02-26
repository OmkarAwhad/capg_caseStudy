package com.capg.plan.service;

import com.capg.plan.dto.ServicePlanRequest;
import com.capg.plan.entity.ServicePlan;
import com.capg.plan.repository.AddOnRepository;
import com.capg.plan.repository.PromoCodeRepository;
import com.capg.plan.repository.ServicePlanRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;

import java.util.Collections;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class PlanManagementServiceTest {

    private ServicePlanRepository servicePlanRepository;
    private AddOnRepository addOnRepository;
    private PromoCodeRepository promoCodeRepository;
    private PlanManagementService planManagementService;

    @BeforeEach
    void setUp() {
        servicePlanRepository = Mockito.mock(ServicePlanRepository.class);
        addOnRepository = Mockito.mock(AddOnRepository.class);
        promoCodeRepository = Mockito.mock(PromoCodeRepository.class);
        planManagementService = new PlanManagementService(servicePlanRepository, addOnRepository, promoCodeRepository);
    }

    @Test
    void createPlan_shouldPersistAndReturnResponse() {
        ServicePlanRequest request = new ServicePlanRequest();
        request.setName("Basic Wash");
        request.setDescription("Simple exterior wash");
        request.setBasePrice(100.0);

        ServicePlan saved = ServicePlan.builder()
                .id(1L)
                .name(request.getName())
                .description(request.getDescription())
                .basePrice(request.getBasePrice())
                .active(true)
                .build();

        when(servicePlanRepository.save(any(ServicePlan.class))).thenReturn(saved);

        var response = planManagementService.createPlan(request);

        assertNotNull(response);
        assertEquals(saved.getId(), response.getId());
        verify(servicePlanRepository).save(any(ServicePlan.class));
    }

    @Test
    void getAllPlans_shouldReturnList() {
        ServicePlan plan = ServicePlan.builder()
                .id(1L)
                .name("Basic Wash")
                .description("Simple exterior wash")
                .basePrice(100.0)
                .active(true)
                .build();

        when(servicePlanRepository.findAll()).thenReturn(Collections.singletonList(plan));

        var list = planManagementService.getAllPlans();

        assertEquals(1, list.size());
        assertEquals(plan.getId(), list.get(0).getId());
    }
}

