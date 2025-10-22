package com.gym.gym_backend.entity;

import jakarta.persistence.*;
import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import jakarta.validation.constraints.*;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.time.LocalDate;
import java.time.LocalDateTime;

@Entity
@Table(name = "staff")
@JsonIgnoreProperties({ "hibernateLazyInitializer", "handler" })
public class Staff {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotBlank(message = "Họ và tên không được để trống")
    @Size(min = 2, max = 100, message = "Họ và tên phải từ 2-100 ký tự")
    @Column(name = "full_name", nullable = false, length = 100)
    private String fullName;

    @NotBlank(message = "Email không được để trống")
    @Email(message = "Email không hợp lệ")
    @Column(name = "email", nullable = false, unique = true, length = 100)
    private String email;

    @NotBlank(message = "Số điện thoại không được để trống")
    @Pattern(regexp = "^[0-9]{10,11}$", message = "Số điện thoại không hợp lệ")
    @Column(name = "phone", nullable = false, length = 15)
    private String phone;

    @NotNull(message = "Vị trí công việc không được để trống")
    @Column(name = "position_id", nullable = false)
    private Long positionId;

    @Column(name = "position_name", length = 100)
    private String positionName;

    @Column(name = "position_level", length = 50)
    private String positionLevel;

    @Column(name = "specialization", length = 200)
    private String specialization;

    @NotNull(message = "Ngày vào làm không được để trống")
    @JsonFormat(pattern = "yyyy-MM-dd", shape = JsonFormat.Shape.STRING)
    @Column(name = "hire_date", nullable = false)
    private LocalDate hireDate;

    @NotNull(message = "Lương không được để trống")
    @Min(value = 1, message = "Lương phải lớn hơn 0")
    @Column(name = "salary", nullable = false)
    private Double salary;

    @Column(name = "is_active", nullable = false)
    private Boolean isActive = true;

    @Column(name = "address", length = 500)
    private String address;

    @JsonFormat(pattern = "yyyy-MM-dd", shape = JsonFormat.Shape.STRING)
    @Column(name = "date_of_birth")
    private LocalDate dateOfBirth;

    @Column(name = "gender", length = 10)
    private String gender;

    @Column(name = "avatar", length = 500)
    private String avatar;

    // Emergency Contact Information
    @Column(name = "emergency_contact_name", length = 100)
    private String emergencyContactName;

    @Column(name = "emergency_contact_phone", length = 15)
    private String emergencyContactPhone;

    @Column(name = "emergency_contact_relationship", length = 50)
    private String emergencyContactRelationship;

    // Work Schedule (stored as JSON string or separate fields)
    @Column(name = "work_schedule_monday", length = 100)
    private String workScheduleMonday;

    @Column(name = "work_schedule_tuesday", length = 100)
    private String workScheduleTuesday;

    @Column(name = "work_schedule_wednesday", length = 100)
    private String workScheduleWednesday;

    @Column(name = "work_schedule_thursday", length = 100)
    private String workScheduleThursday;

    @Column(name = "work_schedule_friday", length = 100)
    private String workScheduleFriday;

    @Column(name = "work_schedule_saturday", length = 100)
    private String workScheduleSaturday;

    @Column(name = "work_schedule_sunday", length = 100)
    private String workScheduleSunday;

    @Column(name = "notes", length = 1000)
    private String notes;

    @CreationTimestamp
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @UpdateTimestamp
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    @Column(name = "updated_at")
    private LocalDateTime updatedAt;

    // Constructors
    public Staff() {
        this.isActive = true; // Set default value
    }

    public Staff(String fullName, String email, String phone, Long positionId,
            String positionName, String positionLevel, LocalDate hireDate, Double salary) {
        this.fullName = fullName;
        this.email = email;
        this.phone = phone;
        this.positionId = positionId;
        this.positionName = positionName;
        this.positionLevel = positionLevel;
        this.hireDate = hireDate;
        this.salary = salary;
        this.isActive = true;
    }

    // Getters and Setters
    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getFullName() {
        return fullName;
    }

    public void setFullName(String fullName) {
        this.fullName = fullName != null ? fullName.trim() : null;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email != null ? email.trim().toLowerCase() : null;
    }

    public String getPhone() {
        return phone;
    }

    public void setPhone(String phone) {
        this.phone = phone != null ? phone.trim().replaceAll("\\s+", "") : null;
    }

    public Long getPositionId() {
        return positionId;
    }

    public void setPositionId(Long positionId) {
        this.positionId = positionId;
    }

    public String getPositionName() {
        return positionName;
    }

    public void setPositionName(String positionName) {
        this.positionName = positionName;
    }

    public String getPositionLevel() {
        return positionLevel;
    }

    public void setPositionLevel(String positionLevel) {
        this.positionLevel = positionLevel;
    }

    public String getSpecialization() {
        return specialization;
    }

    public void setSpecialization(String specialization) {
        this.specialization = specialization;
    }

    public LocalDate getHireDate() {
        return hireDate;
    }

    public void setHireDate(LocalDate hireDate) {
        this.hireDate = hireDate;
    }

    public Double getSalary() {
        return salary;
    }

    public void setSalary(Double salary) {
        this.salary = salary;
    }

    public Boolean getIsActive() {
        return isActive;
    }

    public void setIsActive(Boolean isActive) {
        this.isActive = isActive != null ? isActive : true;
    }

    public String getAddress() {
        return address;
    }

    public void setAddress(String address) {
        this.address = address;
    }

    public LocalDate getDateOfBirth() {
        return dateOfBirth;
    }

    public void setDateOfBirth(LocalDate dateOfBirth) {
        this.dateOfBirth = dateOfBirth;
    }

    public String getGender() {
        return gender;
    }

    public void setGender(String gender) {
        this.gender = gender;
    }

    public String getAvatar() {
        return avatar;
    }

    public void setAvatar(String avatar) {
        this.avatar = avatar;
    }

    public String getEmergencyContactName() {
        return emergencyContactName;
    }

    public void setEmergencyContactName(String emergencyContactName) {
        this.emergencyContactName = emergencyContactName;
    }

    public String getEmergencyContactPhone() {
        return emergencyContactPhone;
    }

    public void setEmergencyContactPhone(String emergencyContactPhone) {
        this.emergencyContactPhone = emergencyContactPhone;
    }

    public String getEmergencyContactRelationship() {
        return emergencyContactRelationship;
    }

    public void setEmergencyContactRelationship(String emergencyContactRelationship) {
        this.emergencyContactRelationship = emergencyContactRelationship;
    }

    public String getWorkScheduleMonday() {
        return workScheduleMonday;
    }

    public void setWorkScheduleMonday(String workScheduleMonday) {
        this.workScheduleMonday = workScheduleMonday;
    }

    public String getWorkScheduleTuesday() {
        return workScheduleTuesday;
    }

    public void setWorkScheduleTuesday(String workScheduleTuesday) {
        this.workScheduleTuesday = workScheduleTuesday;
    }

    public String getWorkScheduleWednesday() {
        return workScheduleWednesday;
    }

    public void setWorkScheduleWednesday(String workScheduleWednesday) {
        this.workScheduleWednesday = workScheduleWednesday;
    }

    public String getWorkScheduleThursday() {
        return workScheduleThursday;
    }

    public void setWorkScheduleThursday(String workScheduleThursday) {
        this.workScheduleThursday = workScheduleThursday;
    }

    public String getWorkScheduleFriday() {
        return workScheduleFriday;
    }

    public void setWorkScheduleFriday(String workScheduleFriday) {
        this.workScheduleFriday = workScheduleFriday;
    }

    public String getWorkScheduleSaturday() {
        return workScheduleSaturday;
    }

    public void setWorkScheduleSaturday(String workScheduleSaturday) {
        this.workScheduleSaturday = workScheduleSaturday;
    }

    public String getWorkScheduleSunday() {
        return workScheduleSunday;
    }

    public void setWorkScheduleSunday(String workScheduleSunday) {
        this.workScheduleSunday = workScheduleSunday;
    }

    public String getNotes() {
        return notes;
    }

    public void setNotes(String notes) {
        this.notes = notes;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }

    public LocalDateTime getUpdatedAt() {
        return updatedAt;
    }

    public void setUpdatedAt(LocalDateTime updatedAt) {
        this.updatedAt = updatedAt;
    }

    // PrePersist method to set default values
    @PrePersist
    protected void onCreate() {
        if (this.isActive == null) {
            this.isActive = true;
        }
    }

    // Validation methods
    public boolean isValid() {
        return fullName != null && !fullName.trim().isEmpty() &&
                email != null && !email.trim().isEmpty() &&
                phone != null && !phone.trim().isEmpty() &&
                positionId != null &&
                hireDate != null &&
                salary != null && salary > 0;
    }

    @Override
    public String toString() {
        return "Staff{" +
                "id=" + id +
                ", fullName='" + fullName + '\'' +
                ", email='" + email + '\'' +
                ", phone='" + phone + '\'' +
                ", positionId=" + positionId +
                ", positionName='" + positionName + '\'' +
                ", specialization='" + specialization + '\'' +
                ", hireDate=" + hireDate +
                ", salary=" + salary +
                ", isActive=" + isActive +
                '}';
    }
}