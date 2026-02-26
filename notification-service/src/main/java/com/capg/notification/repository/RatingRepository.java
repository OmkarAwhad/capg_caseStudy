package com.capg.notification.repository;

import com.capg.notification.entity.Rating;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface RatingRepository extends JpaRepository<Rating, Long> {

    List<Rating> findByWasherId(Long washerId);
}

