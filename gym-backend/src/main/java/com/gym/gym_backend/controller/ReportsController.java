package com.gym.gym_backend.controller;

import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import jakarta.persistence.TypedQuery;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

import com.gym.gym_backend.entity.Plan;

/**
 * Reports API: cung cấp số liệu tổng quan cho Dashboard/Reports
 */
@RestController
@RequestMapping("/api/reports")
@CrossOrigin(origins = "http://localhost:4200")
public class ReportsController {

    @PersistenceContext
    private EntityManager em;

    // DTO đầy đủ cho summary
    public static class ReportSummaryDto {
        public long totalMembers;
        public long totalStaff;
        public long totalPlans;
        public long activePlans;
        public double totalRevenue;
        public String popularPlan;

        public ReportSummaryDto(long totalMembers, long totalStaff, long totalPlans,
                long activePlans, double totalRevenue, String popularPlan) {
            this.totalMembers = totalMembers;
            this.totalStaff = totalStaff;
            this.totalPlans = totalPlans;
            this.activePlans = activePlans;
            this.totalRevenue = totalRevenue;
            this.popularPlan = popularPlan;
        }
    }

    // DTO cho danh sách gói gần đây
    public static class SimplePlanDto {
        public Long id;
        public String name;
        public Integer duration;
        public Double price;
        public Boolean isActive;

        public SimplePlanDto(Long id, String name, Integer duration, Double price, Boolean isActive) {
            this.id = id;
            this.name = name;
            this.duration = duration;
            this.price = price;
            this.isActive = isActive;
        }
    }

    /**
     * KPI tổng quan cho Dashboard
     */
    @GetMapping("/summary")
    public ResponseEntity<ReportSummaryDto> getSummary() {
        // Đếm tổng số plan
        long totalPlans = em.createQuery("select count(p) from Plan p", Long.class)
                .getSingleResult();

        // Đếm plan đang active
        long activePlans = em.createQuery("select count(p) from Plan p where p.isActive = true", Long.class)
                .getSingleResult();

        // Tính tổng revenue từ các plan active
        Double totalRevenue = em.createQuery(
                "select coalesce(sum(p.price), 0.0) from Plan p where p.isActive = true",
                Double.class)
                .getSingleResult();

        // Tìm plan phổ biến nhất (có giá tốt nhất theo duration/price)
        String popularPlan = "";
        try {
            List<Plan> activePlansList = em.createQuery(
                    "select p from Plan p where p.isActive = true order by p.duration desc, p.price asc",
                    Plan.class)
                    .setMaxResults(1)
                    .getResultList();
            if (!activePlansList.isEmpty()) {
                popularPlan = activePlansList.get(0).getName();
            }
        } catch (Exception e) {
            // Nếu không tìm được thì để trống
        }

        // TODO: Khi có bảng Members và Staff, thêm count vào đây
        long totalMembers = 0;
        long totalStaff = 0;

        // Nếu đã có bảng Member:
        try {
            totalMembers = em.createQuery("select count(m) from Member m", Long.class)
                    .getSingleResult();
        } catch (Exception e) {
            // Bảng Member chưa tồn tại
        }

        // Nếu đã có bảng Staff:
        try {
            totalStaff = em.createQuery("select count(s) from Staff s", Long.class)
                    .getSingleResult();
        } catch (Exception e) {
            // Bảng Staff chưa tồn tại
        }

        return ResponseEntity.ok(new ReportSummaryDto(
                totalMembers,
                totalStaff,
                totalPlans,
                activePlans,
                totalRevenue != null ? totalRevenue : 0.0,
                popularPlan));
    }

    /**
     * Lấy N gói/khóa học tạo gần nhất
     */
    @GetMapping("/recent-plans")
    public ResponseEntity<List<SimplePlanDto>> getRecentPlans(
            @RequestParam(defaultValue = "5") int limit) {

        TypedQuery<Plan> q = em.createQuery("select p from Plan p order by p.id desc", Plan.class)
                .setMaxResults(Math.max(1, Math.min(limit, 100))); // tối đa 100

        List<Plan> plans = q.getResultList();

        List<SimplePlanDto> dtos = plans.stream()
                .map(p -> new SimplePlanDto(
                        p.getId(),
                        p.getName(),
                        safeGetDuration(p),
                        safeGetPrice(p),
                        safeGetIsActive(p)))
                .toList();

        return ResponseEntity.ok(dtos);
    }

    /**
     * Endpoint ping để kiểm tra kết nối
     */
    @GetMapping("/health")
    public ResponseEntity<String> health() {
        return ResponseEntity.ok("OK");
    }

    // --- Helper methods ---
    private static Integer safeGetDuration(Plan p) {
        try {
            return (Integer) Plan.class.getMethod("getDuration").invoke(p);
        } catch (Exception ignore) {
            return null;
        }
    }

    private static Double safeGetPrice(Plan p) {
        try {
            Object v = Plan.class.getMethod("getPrice").invoke(p);
            if (v instanceof Double d)
                return d;
            if (v instanceof Number n)
                return n.doubleValue();
            return null;
        } catch (Exception ignore) {
            return null;
        }
    }

    private static Boolean safeGetIsActive(Plan p) {
        try {
            return (Boolean) Plan.class.getMethod("getIsActive").invoke(p);
        } catch (NoSuchMethodException e) {
            try {
                return (Boolean) Plan.class.getMethod("isActive").invoke(p);
            } catch (Exception ignore) {
                return null;
            }
        } catch (Exception ignore) {
            return null;
        }
    }
}