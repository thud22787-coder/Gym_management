package com.gym.gym_backend.service;

import com.gym.gym_backend.entity.Plan;
import com.gym.gym_backend.repository.PlanRepository;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Service
public class PlanService {

    private final PlanRepository planRepository;

    public PlanService(PlanRepository planRepository) {
        this.planRepository = planRepository;
    }

    public List<Plan> getAll() {
        return planRepository.findAll();
    }

    public Optional<Plan> getById(Long id) {
        return planRepository.findById(id);
    }

    public Plan save(Plan plan) {
        return planRepository.save(plan);
    }

    public void delete(Long id) {
        planRepository.deleteById(id);
    }

    public List<Plan> getByStatus(Plan.PlanStatus status) {
        return planRepository.findByStatus(status);
    }

    public List<Plan> getByType(Plan.PlanType type) {
        return planRepository.findByType(type);
    }

    public List<Plan> searchByName(String name) {
        return planRepository.findByNameContainingIgnoreCase(name);
    }

    public boolean existsByName(String name) {
        return planRepository.existsByNameIgnoreCase(name);
    }

    // NEW: Methods to support frontend filters
    public List<Plan> getByActiveStatus(boolean isActive) {
        Plan.PlanStatus status = isActive ? Plan.PlanStatus.ACTIVE : Plan.PlanStatus.INACTIVE;
        return planRepository.findByStatus(status);
    }

    public List<Plan> getByDuration(int durationMonths) {
        int durationDays = durationMonths * 30; // Convert months to days
        return planRepository.findAll().stream()
                .filter(plan -> plan.getDurationDays() != null &&
                        Math.abs(plan.getDurationDays() - durationDays) <= 15) // Allow ±15 days tolerance
                .collect(Collectors.toList());
    }

    public List<Plan> getByPriceRange(BigDecimal minPrice, BigDecimal maxPrice) {
        return planRepository.findAll().stream()
                .filter(plan -> plan.getPrice().compareTo(minPrice) >= 0 &&
                        plan.getPrice().compareTo(maxPrice) <= 0)
                .collect(Collectors.toList());
    }

    // NEW: Comprehensive filter method
    public List<Plan> getFilteredPlans(String status, Integer durationMonths,
            BigDecimal minPrice, BigDecimal maxPrice) {
        List<Plan> plans = planRepository.findAll();

        return plans.stream()
                .filter(plan -> {
                    // Filter by status
                    if (status != null) {
                        boolean isActive = "active".equals(status);
                        Plan.PlanStatus expectedStatus = isActive ? Plan.PlanStatus.ACTIVE : Plan.PlanStatus.INACTIVE;
                        if (plan.getStatus() != expectedStatus) {
                            return false;
                        }
                    }

                    // Filter by duration
                    if (durationMonths != null && plan.getDurationDays() != null) {
                        int expectedDays = durationMonths * 30;
                        if (Math.abs(plan.getDurationDays() - expectedDays) > 15) { // ±15 days tolerance
                            return false;
                        }
                    }

                    // Filter by price range
                    if (minPrice != null && plan.getPrice().compareTo(minPrice) < 0) {
                        return false;
                    }
                    if (maxPrice != null && plan.getPrice().compareTo(maxPrice) > 0) {
                        return false;
                    }

                    return true;
                })
                .collect(Collectors.toList());
    }
}