package com.gym.gym_backend.controller;

import com.gym.gym_backend.entity.Plan;
import com.gym.gym_backend.service.PlanService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;
import java.util.HashMap;

@RestController
@RequestMapping("/api/plans")
@CrossOrigin(origins = "http://localhost:4200")
public class PlanController {

    private final PlanService planService;

    public PlanController(PlanService planService) {
        this.planService = planService;
    }

    @GetMapping
    public List<Plan> getAll(
            @RequestParam(required = false) String status,
            @RequestParam(required = false) Integer duration,
            @RequestParam(required = false) BigDecimal minPrice,
            @RequestParam(required = false) BigDecimal maxPrice) {

        // Nếu có filter parameters, áp dụng filter
        if (status != null || duration != null || minPrice != null || maxPrice != null) {
            return planService.getFilteredPlans(status, duration, minPrice, maxPrice);
        }

        return planService.getAll();
    }

    @GetMapping("/{id}")
    public ResponseEntity<Plan> getById(@PathVariable Long id) {
        return planService.getById(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @PostMapping
    public ResponseEntity<Plan> create(@RequestBody Plan plan) {
        try {
            Plan savedPlan = planService.save(plan);
            return ResponseEntity.ok(savedPlan);
        } catch (Exception e) {
            e.printStackTrace(); // Log lỗi để debug
            return ResponseEntity.badRequest().build();
        }
    }

    @PutMapping("/{id}")
    public ResponseEntity<Plan> update(@PathVariable Long id, @RequestBody Plan plan) {
        return planService.getById(id)
                .map(existing -> {
                    plan.setId(existing.getId());
                    plan.setCreatedAt(existing.getCreatedAt());
                    return ResponseEntity.ok(planService.save(plan));
                })
                .orElse(ResponseEntity.notFound().build());
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        if (planService.getById(id).isPresent()) {
            planService.delete(id);
            return ResponseEntity.noContent().build();
        }
        return ResponseEntity.notFound().build();
    }

    // NEW: Toggle status endpoint mà frontend cần
    @PatchMapping("/{id}/toggle-status")
    public ResponseEntity<Plan> toggleStatus(@PathVariable Long id) {
        return planService.getById(id)
                .map(plan -> {
                    // Toggle status giữa ACTIVE và INACTIVE
                    Plan.PlanStatus newStatus = plan.getStatus() == Plan.PlanStatus.ACTIVE
                            ? Plan.PlanStatus.INACTIVE
                            : Plan.PlanStatus.ACTIVE;
                    plan.setStatus(newStatus);

                    Plan updatedPlan = planService.save(plan);
                    return ResponseEntity.ok(updatedPlan);
                })
                .orElse(ResponseEntity.notFound().build());
    }

    // NEW: Stats endpoint
    @GetMapping("/stats")
    public ResponseEntity<Map<String, Object>> getStats() {
        Map<String, Object> stats = new HashMap<>();
        List<Plan> allPlans = planService.getAll();

        long activeCount = allPlans.stream()
                .filter(p -> p.getStatus() == Plan.PlanStatus.ACTIVE)
                .count();
        long inactiveCount = allPlans.stream()
                .filter(p -> p.getStatus() == Plan.PlanStatus.INACTIVE)
                .count();

        stats.put("total", allPlans.size());
        stats.put("active", activeCount);
        stats.put("inactive", inactiveCount);

        return ResponseEntity.ok(stats);
    }

    // Existing endpoints với cải tiến
    @GetMapping("/status/{status}")
    public List<Plan> getByStatus(@PathVariable Plan.PlanStatus status) {
        return planService.getByStatus(status);
    }

    @GetMapping("/type/{type}")
    public List<Plan> getByType(@PathVariable Plan.PlanType type) {
        return planService.getByType(type);
    }

    // Fixed: Đổi param từ "name" thành "q" để khớp với frontend
    @GetMapping("/search")
    public List<Plan> searchByName(@RequestParam("q") String query) {
        return planService.searchByName(query);
    }
}