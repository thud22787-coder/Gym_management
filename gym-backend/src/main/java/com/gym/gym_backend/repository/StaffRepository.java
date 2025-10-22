package com.gym.gym_backend.repository;

import com.gym.gym_backend.entity.Staff;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

@Repository
public interface StaffRepository extends JpaRepository<Staff, Long> {

        // Find by email (for unique validation)
        Optional<Staff> findByEmail(String email);

        // Find by phone (for unique validation)
        Optional<Staff> findByPhone(String phone);

        // Check if email exists excluding current staff (for updates)
        @Query("SELECT COUNT(s) > 0 FROM Staff s WHERE s.email = :email AND s.id != :excludeId")
        boolean existsByEmailAndIdNot(@Param("email") String email, @Param("excludeId") Long excludeId);

        // Check if phone exists excluding current staff (for updates)
        @Query("SELECT COUNT(s) > 0 FROM Staff s WHERE s.phone = :phone AND s.id != :excludeId")
        boolean existsByPhoneAndIdNot(@Param("phone") String phone, @Param("excludeId") Long excludeId);

        // Find active staff
        List<Staff> findByIsActiveTrue();

        // Find inactive staff
        List<Staff> findByIsActiveFalse();

        // Count active staff
        @Query("SELECT COUNT(s) FROM Staff s WHERE s.isActive = true")
        long countActiveStaff();

        // Count total staff
        @Query("SELECT COUNT(s) FROM Staff s")
        long countTotalStaff();

        // Count trainers (assuming trainer is a position)
        @Query("SELECT COUNT(s) FROM Staff s WHERE s.positionLevel = 'trainer' AND s.isActive = true")
        long countTrainers();

        // Calculate average salary
        @Query("SELECT AVG(s.salary) FROM Staff s WHERE s.isActive = true")
        Double calculateAverageSalary();

        // Count new hires this month
        @Query("SELECT COUNT(s) FROM Staff s WHERE YEAR(s.hireDate) = YEAR(CURRENT_DATE) AND MONTH(s.hireDate) = MONTH(CURRENT_DATE)")
        long countNewHiresThisMonth();

        // Find staff by position
        Page<Staff> findByPositionId(Long positionId, Pageable pageable);

        // Find staff by position and active status
        Page<Staff> findByPositionIdAndIsActive(Long positionId, Boolean isActive, Pageable pageable);

        // Find staff by active status
        Page<Staff> findByIsActive(Boolean isActive, Pageable pageable);

        // ENHANCED Search staff with multiple criteria - FIXED VERSION
        @Query("SELECT s FROM Staff s WHERE " +
                        "(:search IS NULL OR :search = '' OR " +
                        "LOWER(TRIM(s.fullName)) LIKE LOWER(CONCAT('%', TRIM(:search), '%')) OR " +
                        "LOWER(TRIM(s.email)) LIKE LOWER(CONCAT('%', TRIM(:search), '%')) OR " +
                        "REPLACE(s.phone, ' ', '') LIKE CONCAT('%', REPLACE(:search, ' ', ''), '%')) AND " +
                        "(:positionId IS NULL OR s.positionId = :positionId) AND " +
                        "(:isActive IS NULL OR s.isActive = :isActive)")
        Page<Staff> findStaffWithFilters(
                        @Param("search") String search,
                        @Param("positionId") Long positionId,
                        @Param("isActive") Boolean isActive,
                        Pageable pageable);

        // DEBUG: Simple query to test database connection
        @Query("SELECT s FROM Staff s")
        List<Staff> findAllStaffDebug();

        // DEBUG: Count all records with detailed breakdown
        @Query("SELECT " +
                        "COUNT(*) as total, " +
                        "COUNT(CASE WHEN s.isActive = true THEN 1 END) as active, " +
                        "COUNT(CASE WHEN s.isActive = false THEN 1 END) as inactive " +
                        "FROM Staff s")
        Object[] countStaffBreakdown();

        // Find staff hired in date range
        @Query("SELECT s FROM Staff s WHERE s.hireDate BETWEEN :startDate AND :endDate")
        List<Staff> findByHireDateBetween(@Param("startDate") LocalDate startDate, @Param("endDate") LocalDate endDate);

        // Find staff by specialization
        @Query("SELECT s FROM Staff s WHERE LOWER(s.specialization) LIKE LOWER(CONCAT('%', :specialization, '%'))")
        List<Staff> findBySpecializationContaining(@Param("specialization") String specialization);

        // Find staff with salary in range
        @Query("SELECT s FROM Staff s WHERE s.salary BETWEEN :minSalary AND :maxSalary")
        List<Staff> findBySalaryBetween(@Param("minSalary") Double minSalary, @Param("maxSalary") Double maxSalary);

        // Custom query for dashboard stats - ENHANCED VERSION
        @Query("SELECT " +
                        "COUNT(s) as totalStaff, " +
                        "COUNT(CASE WHEN s.isActive = true THEN 1 END) as activeStaff, " +
                        "COUNT(CASE WHEN s.positionLevel = 'trainer' AND s.isActive = true THEN 1 END) as trainers, " +
                        "AVG(CASE WHEN s.isActive = true THEN s.salary END) as averageSalary, " +
                        "COUNT(CASE WHEN YEAR(s.hireDate) = YEAR(CURRENT_DATE) AND MONTH(s.hireDate) = MONTH(CURRENT_DATE) THEN 1 END) as newHiresThisMonth "
                        +
                        "FROM Staff s")
        Object[] getStaffStats();

        // Find staff by gender
        List<Staff> findByGender(String gender);

        // Find staff by position level (junior, senior, lead, manager, etc.)
        List<Staff> findByPositionLevel(String positionLevel);

        // Find staff hired after certain date
        @Query("SELECT s FROM Staff s WHERE s.hireDate >= :date")
        List<Staff> findStaffHiredAfter(@Param("date") LocalDate date);

        // Find staff with emergency contact info
        @Query("SELECT s FROM Staff s WHERE s.emergencyContactName IS NOT NULL AND s.emergencyContactPhone IS NOT NULL")
        List<Staff> findStaffWithEmergencyContact();

        // Find staff without emergency contact info
        @Query("SELECT s FROM Staff s WHERE s.emergencyContactName IS NULL OR s.emergencyContactPhone IS NULL")
        List<Staff> findStaffWithoutEmergencyContact();

        // Custom query to get staff with their work schedule for a specific day
        @Query("SELECT s FROM Staff s WHERE " +
                        "(CASE " +
                        "WHEN :dayOfWeek = 'MONDAY' THEN s.workScheduleMonday " +
                        "WHEN :dayOfWeek = 'TUESDAY' THEN s.workScheduleTuesday " +
                        "WHEN :dayOfWeek = 'WEDNESDAY' THEN s.workScheduleWednesday " +
                        "WHEN :dayOfWeek = 'THURSDAY' THEN s.workScheduleThursday " +
                        "WHEN :dayOfWeek = 'FRIDAY' THEN s.workScheduleFriday " +
                        "WHEN :dayOfWeek = 'SATURDAY' THEN s.workScheduleSaturday " +
                        "WHEN :dayOfWeek = 'SUNDAY' THEN s.workScheduleSunday " +
                        "END) IS NOT NULL AND s.isActive = true")
        List<Staff> findStaffWorkingOnDay(@Param("dayOfWeek") String dayOfWeek);

        // Find staff by multiple specializations
        @Query("SELECT DISTINCT s FROM Staff s WHERE " +
                        "s.specialization IS NOT NULL AND (" +
                        "LOWER(s.specialization) LIKE LOWER(CONCAT('%', :spec1, '%')) OR " +
                        "LOWER(s.specialization) LIKE LOWER(CONCAT('%', :spec2, '%')) OR " +
                        "LOWER(s.specialization) LIKE LOWER(CONCAT('%', :spec3, '%')))")
        List<Staff> findByMultipleSpecializations(
                        @Param("spec1") String spec1,
                        @Param("spec2") String spec2,
                        @Param("spec3") String spec3);

        // Advanced search query
        @Query("SELECT s FROM Staff s WHERE " +
                        "(:fullName IS NULL OR LOWER(s.fullName) LIKE LOWER(CONCAT('%', :fullName, '%'))) AND " +
                        "(:email IS NULL OR LOWER(s.email) LIKE LOWER(CONCAT('%', :email, '%'))) AND " +
                        "(:phone IS NULL OR s.phone LIKE CONCAT('%', :phone, '%')) AND " +
                        "(:positionId IS NULL OR s.positionId = :positionId) AND " +
                        "(:positionLevel IS NULL OR s.positionLevel = :positionLevel) AND " +
                        "(:specialization IS NULL OR LOWER(s.specialization) LIKE LOWER(CONCAT('%', :specialization, '%'))) AND "
                        +
                        "(:isActive IS NULL OR s.isActive = :isActive) AND " +
                        "(:minSalary IS NULL OR s.salary >= :minSalary) AND " +
                        "(:maxSalary IS NULL OR s.salary <= :maxSalary) AND " +
                        "(:startHireDate IS NULL OR s.hireDate >= :startHireDate) AND " +
                        "(:endHireDate IS NULL OR s.hireDate <= :endHireDate)")
        Page<Staff> findStaffWithAdvancedFilters(
                        @Param("fullName") String fullName,
                        @Param("email") String email,
                        @Param("phone") String phone,
                        @Param("positionId") Long positionId,
                        @Param("positionLevel") String positionLevel,
                        @Param("specialization") String specialization,
                        @Param("isActive") Boolean isActive,
                        @Param("minSalary") Double minSalary,
                        @Param("maxSalary") Double maxSalary,
                        @Param("startHireDate") LocalDate startHireDate,
                        @Param("endHireDate") LocalDate endDate,
                        Pageable pageable);
}