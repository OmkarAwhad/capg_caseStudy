package com.capg.identity.service;

import com.capg.identity.dto.AdminUserSummary;
import com.capg.identity.dto.UpdateUserStatusRequest;
import com.capg.identity.entity.User;
import com.capg.identity.exception.ResourceNotFoundException;
import com.capg.identity.repository.UserRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
public class AdminUserService {

    private static final Logger log = LoggerFactory.getLogger(AdminUserService.class);

    private final UserRepository userRepository;

    public AdminUserService(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    @Transactional(readOnly = true)
    public List<AdminUserSummary> getAllUsers() {
        return userRepository.findAll()
                .stream()
                .map(this::toAdminSummary)
                .collect(Collectors.toList());
    }

    @Transactional
    public AdminUserSummary updateUserStatus(Long userId, UpdateUserStatusRequest request) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User not found with id " + userId));
        log.info("Updating status for user {} to {}", user.getEmail(), request.getActive());
        user.setActive(request.getActive());
        userRepository.save(user);
        return toAdminSummary(user);
    }

    private AdminUserSummary toAdminSummary(User user) {
        return AdminUserSummary.builder()
                .id(user.getId())
                .fullName(user.getFullName())
                .email(user.getEmail())
                .role(user.getRole())
                .active(user.isActive())
                .build();
    }
}

