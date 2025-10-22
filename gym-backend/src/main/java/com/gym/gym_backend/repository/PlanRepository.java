package com.gym.gym_backend.repository;

import com.gym.gym_backend.entity.Plan;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface PlanRepository extends JpaRepository<Plan, Long> {

    List<Plan> findByStatus(Plan.PlanStatus status);

    List<Plan> findByType(Plan.PlanType type);

    List<Plan> findByNameContainingIgnoreCase(String name);

    boolean existsByNameIgnoreCase(String name);
}