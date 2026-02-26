package com.capg.plan.controller;

import com.capg.plan.dto.AddOnRequest;
import com.capg.plan.dto.PromoCodeRequest;
import com.capg.plan.dto.ServicePlanRequest;
import com.capg.plan.dto.ServicePlanResponse;
import com.capg.plan.entity.AddOn;
import com.capg.plan.entity.PromoCode;
import com.capg.plan.service.PlanManagementService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping
public class PlanController {

    private final PlanManagementService planManagementService;

    public PlanController(PlanManagementService planManagementService) {
        this.planManagementService = planManagementService;
    }

    @PostMapping("/plans")
    public ResponseEntity<ServicePlanResponse> createPlan(@Valid @RequestBody ServicePlanRequest request) {
        return ResponseEntity.ok(planManagementService.createPlan(request));
    }

    @GetMapping("/plans")
    public ResponseEntity<List<ServicePlanResponse>> getPlans() {
        return ResponseEntity.ok(planManagementService.getAllPlans());
    }

    @PutMapping("/plans/{id}")
    public ResponseEntity<ServicePlanResponse> updatePlan(@PathVariable("id") Long id,
                                                          @Valid @RequestBody ServicePlanRequest request) {
        return ResponseEntity.ok(planManagementService.updatePlan(id, request));
    }

    @GetMapping("/internal/plans/{id}")
    public ResponseEntity<ServicePlanResponse> getPlanById(@PathVariable("id") Long id) {
        return ResponseEntity.ok(planManagementService.getPlanById(id));
    }

    @PostMapping("/addons")
    public ResponseEntity<AddOn> createAddon(@Valid @RequestBody AddOnRequest request) {
        return ResponseEntity.ok(planManagementService.createAddOn(request));
    }

    @PostMapping("/promocodes")
    public ResponseEntity<PromoCode> createPromoCode(@Valid @RequestBody PromoCodeRequest request) {
        return ResponseEntity.ok(planManagementService.createPromoCode(request));
    }
}

