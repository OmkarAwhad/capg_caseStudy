package com.capg.identity.controller;

import com.capg.identity.dto.AdminUserSummary;
import com.capg.identity.dto.UpdateUserStatusRequest;
import com.capg.identity.service.AdminUserService;
import jakarta.validation.Valid;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/admin/users")
public class AdminUserController {

    private static final Logger log = LoggerFactory.getLogger(AdminUserController.class);

    private final AdminUserService adminUserService;

    public AdminUserController(AdminUserService adminUserService) {
        this.adminUserService = adminUserService;
    }

    @GetMapping
    public ResponseEntity<List<AdminUserSummary>> getAllUsers() {
        log.info("Admin listing all users");
        return ResponseEntity.ok(adminUserService.getAllUsers());
    }

    @PutMapping("/{id}/status")
    public ResponseEntity<AdminUserSummary> updateUserStatus(@PathVariable("id") Long id,
                                                             @Valid @RequestBody UpdateUserStatusRequest request) {
        log.info("Admin updating status for user {}", id);
        return ResponseEntity.ok(adminUserService.updateUserStatus(id, request));
    }
}

