package com.gym.gym_backend.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import com.fasterxml.jackson.annotation.JsonProperty;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Table(name = "plans")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class Plan {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String name;

    private String description;

    @Column(nullable = false)
    private BigDecimal price;

    @Column(name = "duration_days", nullable = false)
    private Integer durationDays;

    @Enumerated(EnumType.STRING)
    private PlanType type;

    @Enumerated(EnumType.STRING)
    private PlanStatus status;

    @Column(name = "max_members")
    private Integer maxMembers;

    @Column(name = "current_members")
    private Integer currentMembers = 0;

    @Column(name = "instructor_name")
    private String instructorName;

    @Column(name = "schedule_time")
    private String scheduleTime;

    @Column(name = "created_at")
    private LocalDateTime createdAt;

    @Column(name = "updated_at")
    private LocalDateTime updatedAt;

    public enum PlanType {
        MEMBERSHIP, CLASS, PERSONAL_TRAINING
    }

    public enum PlanStatus {
        ACTIVE, INACTIVE, ARCHIVED
    }

    // 🔥 THÊM HELPER METHODS để tương thích với Frontend

    @JsonProperty("duration") // Map cho frontend
    public Integer getDuration() {
        return durationDays != null ? durationDays / 30 : null; // Convert days to months
    }

    @JsonProperty("duration") // Accept từ frontend
    public void setDuration(Integer months) {
        this.durationDays = months != null ? months * 30 : null; // Convert months to days
    }

    @JsonProperty("isActive") // Map cho frontend
    public Boolean getIsActive() {
        return status == PlanStatus.ACTIVE;
    }

    @JsonProperty("isActive") // Accept từ frontend
    public void setIsActive(Boolean isActive) {
        this.status = (isActive != null && isActive) ? PlanStatus.ACTIVE : PlanStatus.INACTIVE;
    }

    @PrePersist
    protected void onCreate() {
        createdAt = LocalDateTime.now();
        updatedAt = LocalDateTime.now();
        if (status == null)
            status = PlanStatus.ACTIVE;
        if (type == null)
            type = PlanType.MEMBERSHIP;
        if (currentMembers == null)
            currentMembers = 0;
    }

    @PreUpdate
    protected void onUpdate() {
        updatedAt = LocalDateTime.now();
    }
}