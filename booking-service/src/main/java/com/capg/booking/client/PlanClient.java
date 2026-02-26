package com.capg.booking.client;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

import java.util.Map;

@FeignClient(name = "plan-service", path = "/internal/plans")
public interface PlanClient {

    @GetMapping("/{id}")
    Map<String, Object> getPlanById(@PathVariable("id") Long id);
}

