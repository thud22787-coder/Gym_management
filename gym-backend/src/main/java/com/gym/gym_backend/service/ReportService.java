package com.gym.gym_backend.service;

import com.gym.gym_backend.entity.Plan;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import jakarta.persistence.TypedQuery;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Transactional(readOnly = true)
public class ReportService {

    @PersistenceContext
    private EntityManager em;

    /** DTO KPI tổng quan cho Dashboard/Reports */
    public static class ReportSummaryDto {
        public long totalPlans;
        public long activePlans;

        public ReportSummaryDto(long totalPlans, long activePlans) {
            this.totalPlans = totalPlans;
            this.activePlans = activePlans;
        }
    }

    /** DTO hiển thị gói/khóa học gần đây */
    public static class SimplePlanDto {
        public Long id;
        public String name;
        public Integer duration; // đổi kiểu nếu entity khác
        public Double price; // đổi sang BigDecimal nếu dùng BigDecimal
        public Boolean isActive;

        public SimplePlanDto(Long id, String name, Integer duration, Double price, Boolean isActive) {
            this.id = id;
            this.name = name;
            this.duration = duration;
            this.price = price;
            this.isActive = isActive;
        }
    }

    /** Lấy KPI tổng quan: tổng số gói, số gói đang active */
    public ReportSummaryDto getSummary() {
        long totalPlans = em.createQuery("select count(p) from Plan p", Long.class)
                .getSingleResult();

        long activePlans = em.createQuery("select count(p) from Plan p where p.isActive = true", Long.class)
                .getSingleResult();

        return new ReportSummaryDto(totalPlans, activePlans);
    }

    /**
     * Lấy N gói gần đây nhất (sắp xếp theo id giảm dần).
     * - Nếu bạn có trường createdAt thì nên order theo createdAt thay vì id.
     */
    public List<SimplePlanDto> getRecentPlans(int limit) {
        TypedQuery<Plan> q = em.createQuery("select p from Plan p order by p.id desc", Plan.class)
                .setMaxResults(Math.max(1, limit));

        List<Plan> plans = q.getResultList();

        return plans.stream()
                .map(p -> new SimplePlanDto(
                        p.getId(),
                        safeGetName(p),
                        safeGetDuration(p),
                        safeGetPrice(p),
                        safeGetIsActive(p)))
                .toList();
    }

    // --------- Helper: an toàn nếu tên getter ở entity khác nhau ----------
    private static String safeGetName(Plan p) {
        try {
            return (String) Plan.class.getMethod("getName").invoke(p);
        } catch (Exception ignore) {
            return null;
        }
    }

    private static Integer safeGetDuration(Plan p) {
        // đổi thành getDurationDays() nếu entity dùng tên đó
        try {
            return (Integer) Plan.class.getMethod("getDuration").invoke(p);
        } catch (Exception ignore) {
            return null;
        }
    }

    private static Double safeGetPrice(Plan p) {
        // hỗ trợ mọi Number → Double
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
