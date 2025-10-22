package com.gym.gym_backend.entity;

import jakarta.persistence.*;
import jakarta.validation.constraints.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.Period;

@Entity
@Table(name = "members")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class Member {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true, length = 20)
    @NotBlank(message = "Mã hội viên không được để trống")
    private String memberCode;

    @Column(nullable = false, length = 100)
    @NotBlank(message = "Họ tên không được để trống")
    private String fullName;

    @Column(nullable = false, unique = true, length = 100)
    @Email(message = "Email không hợp lệ")
    @NotBlank(message = "Email không được để trống")
    private String email;

    @Column(nullable = false, length = 15)
    @Pattern(regexp = "^[0-9]{10,11}$", message = "Số điện thoại phải từ 10-11 chữ số")
    @NotBlank(message = "Số điện thoại không được để trống")
    private String phoneNumber;

    @Column(nullable = false)
    @NotNull(message = "Ngày sinh không được để trống")
    private LocalDate dateOfBirth;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 10)
    private Gender gender;

    @Column(length = 255)
    private String address;

    @Column(nullable = false)
    private LocalDate membershipStartDate;

    @Column(nullable = false)
    private LocalDate membershipEndDate;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private MembershipStatus status;

    @Column(length = 50)
    private String membershipPlan;

    // ✅ Tiền tệ nên dùng BigDecimal + precision/scale
    @Column(precision = 10, scale = 2)
    private BigDecimal membershipFee;

    @Column(length = 500)
    private String notes;

    @Column(length = 255)
    private String profileImage;

    @CreationTimestamp
    @Column(nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @UpdateTimestamp
    @Column(nullable = false)
    private LocalDateTime updatedAt;

    @Column(length = 50)
    private String createdBy;

    @Column(length = 50)
    private String updatedBy;

    public enum Gender {
        MALE("Nam"),
        FEMALE("Nữ"),
        OTHER("Khác");

        private final String displayName;

        Gender(String displayName) {
            this.displayName = displayName;
        }

        public String getDisplayName() {
            return displayName;
        }
    }

    public enum MembershipStatus {
        ACTIVE("Đang hoạt động"),
        EXPIRED("Hết hạn"),
        SUSPENDED("Tạm ngừng"),
        CANCELLED("Đã hủy");

        private final String displayName;

        MembershipStatus(String displayName) {
            this.displayName = displayName;
        }

        public String getDisplayName() {
            return displayName;
        }
    }

    // Helpers
    public boolean isActiveMember() {
        return status == MembershipStatus.ACTIVE && membershipEndDate.isAfter(LocalDate.now());
    }

    public long getDaysUntilExpiration() {
        return LocalDate.now().until(membershipEndDate).getDays();
    }

    // ✅ Sửa cách tính tuổi chính xác (tính cả ngày/tháng)
    public int getAge() {
        return Period.between(dateOfBirth, LocalDate.now()).getYears();
    }
}
