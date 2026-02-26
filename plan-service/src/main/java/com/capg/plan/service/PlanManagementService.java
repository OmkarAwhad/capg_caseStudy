package com.capg.plan.service;

import com.capg.plan.dto.AddOnRequest;
import com.capg.plan.dto.PromoCodeRequest;
import com.capg.plan.dto.ServicePlanRequest;
import com.capg.plan.dto.ServicePlanResponse;
import com.capg.plan.entity.AddOn;
import com.capg.plan.entity.PromoCode;
import com.capg.plan.entity.ServicePlan;
import com.capg.plan.exception.ResourceNotFoundException;
import com.capg.plan.repository.AddOnRepository;
import com.capg.plan.repository.PromoCodeRepository;
import com.capg.plan.repository.ServicePlanRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
public class PlanManagementService {

    private static final Logger log = LoggerFactory.getLogger(PlanManagementService.class);

    private final ServicePlanRepository servicePlanRepository;
    private final AddOnRepository addOnRepository;
    private final PromoCodeRepository promoCodeRepository;

    public PlanManagementService(ServicePlanRepository servicePlanRepository,
                                 AddOnRepository addOnRepository,
                                 PromoCodeRepository promoCodeRepository) {
        this.servicePlanRepository = servicePlanRepository;
        this.addOnRepository = addOnRepository;
        this.promoCodeRepository = promoCodeRepository;
    }

    @Transactional
    public ServicePlanResponse createPlan(ServicePlanRequest request) {
        ServicePlan plan = ServicePlan.builder()
                .name(request.getName())
                .description(request.getDescription())
                .basePrice(request.getBasePrice())
                .active(true)
                .build();
        ServicePlan saved = servicePlanRepository.save(plan);
        log.info("Created service plan {}", saved.getId());
        return toResponse(saved);
    }

    @Transactional(readOnly = true)
    public List<ServicePlanResponse> getAllPlans() {
        return servicePlanRepository.findAll().stream()
                .map(this::toResponse)
                .collect(Collectors.toList());
    }

    @Transactional
    public ServicePlanResponse updatePlan(Long id, ServicePlanRequest request) {
        ServicePlan plan = servicePlanRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Service plan not found with id " + id));
        plan.setName(request.getName());
        plan.setDescription(request.getDescription());
        plan.setBasePrice(request.getBasePrice());
        ServicePlan saved = servicePlanRepository.save(plan);
        log.info("Updated service plan {}", saved.getId());
        return toResponse(saved);
    }

    @Transactional
    public AddOn createAddOn(AddOnRequest request) {
        AddOn addOn = AddOn.builder()
                .name(request.getName())
                .description(request.getDescription())
                .price(request.getPrice())
                .active(true)
                .build();
        AddOn saved = addOnRepository.save(addOn);
        log.info("Created addon {}", saved.getId());
        return saved;
    }

    @Transactional
    public PromoCode createPromoCode(PromoCodeRequest request) {
        PromoCode promo = PromoCode.builder()
                .code(request.getCode())
                .discountPercent(request.getDiscountPercent())
                .validFrom(request.getValidFrom())
                .validTo(request.getValidTo())
                .active(true)
                .build();
        PromoCode saved = promoCodeRepository.save(promo);
        log.info("Created promocode {}", saved.getId());
        return saved;
    }

    @Transactional(readOnly = true)
    public ServicePlanResponse getPlanById(Long id) {
        ServicePlan plan = servicePlanRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Service plan not found with id " + id));
        return toResponse(plan);
    }

    private ServicePlanResponse toResponse(ServicePlan plan) {
        return ServicePlanResponse.builder()
                .id(plan.getId())
                .name(plan.getName())
                .description(plan.getDescription())
                .basePrice(plan.getBasePrice())
                .active(plan.isActive())
                .build();
    }
}

