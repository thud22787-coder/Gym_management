package com.gym.gym_backend.repository;

import com.gym.gym_backend.entity.Member;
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
public interface MemberRepository extends JpaRepository<Member, Long> {

    // Tìm hội viên theo mã hội viên
    Optional<Member> findByMemberCode(String memberCode);

    // Tìm hội viên theo email
    Optional<Member> findByEmail(String email);

    // Tìm hội viên theo số điện thoại
    Optional<Member> findByPhoneNumber(String phoneNumber);

    // Kiểm tra mã hội viên đã tồn tại
    boolean existsByMemberCode(String memberCode);

    // Kiểm tra email đã tồn tại
    boolean existsByEmail(String email);

    // Kiểm tra số điện thoại đã tồn tại
    boolean existsByPhoneNumber(String phoneNumber);

    // Tìm hội viên theo trạng thái
    List<Member> findByStatus(Member.MembershipStatus status);

    // Tìm hội viên đang hoạt động
    @Query("SELECT m FROM Member m WHERE m.status = 'ACTIVE' AND m.membershipEndDate > CURRENT_DATE")
    List<Member> findActiveMembers();

    // Tìm hội viên sắp hết hạn (trong vòng số ngày nhất định)
    @Query("SELECT m FROM Member m WHERE m.status = 'ACTIVE' AND m.membershipEndDate BETWEEN CURRENT_DATE AND :endDate")
    List<Member> findMembersExpiringBefore(@Param("endDate") LocalDate endDate);

    // Tìm hội viên đã hết hạn
    @Query("SELECT m FROM Member m WHERE m.membershipEndDate < CURRENT_DATE")
    List<Member> findExpiredMembers();

    // Tìm kiếm hội viên theo tên hoặc mã hội viên
    @Query("SELECT m FROM Member m WHERE " +
            "LOWER(m.fullName) LIKE LOWER(CONCAT('%', :keyword, '%')) OR " +
            "LOWER(m.memberCode) LIKE LOWER(CONCAT('%', :keyword, '%')) OR " +
            "LOWER(m.email) LIKE LOWER(CONCAT('%', :keyword, '%'))")
    Page<Member> searchMembers(@Param("keyword") String keyword, Pageable pageable);

    // Tìm kiếm hội viên theo nhiều tiêu chí
    @Query("SELECT m FROM Member m WHERE " +
            "(:fullName IS NULL OR LOWER(m.fullName) LIKE LOWER(CONCAT('%', :fullName, '%'))) AND " +
            "(:email IS NULL OR LOWER(m.email) LIKE LOWER(CONCAT('%', :email, '%'))) AND " +
            "(:phoneNumber IS NULL OR m.phoneNumber LIKE CONCAT('%', :phoneNumber, '%')) AND " +
            "(:status IS NULL OR m.status = :status) AND " +
            "(:membershipPlan IS NULL OR LOWER(m.membershipPlan) LIKE LOWER(CONCAT('%', :membershipPlan, '%')))")
    Page<Member> findMembersByCriteria(
            @Param("fullName") String fullName,
            @Param("email") String email,
            @Param("phoneNumber") String phoneNumber,
            @Param("status") Member.MembershipStatus status,
            @Param("membershipPlan") String membershipPlan,
            Pageable pageable);

    // Đếm số hội viên theo trạng thái
    long countByStatus(Member.MembershipStatus status);

    // Đếm tổng số hội viên đang hoạt động
    @Query("SELECT COUNT(m) FROM Member m WHERE m.status = 'ACTIVE' AND m.membershipEndDate > CURRENT_DATE")
    long countActiveMembers();

    // Tìm hội viên theo gói tập
    List<Member> findByMembershipPlan(String membershipPlan);

    // Tìm hội viên được tạo trong khoảng thời gian
    @Query("SELECT m FROM Member m WHERE m.createdAt BETWEEN :startDate AND :endDate")
    List<Member> findMembersCreatedBetween(@Param("startDate") LocalDate startDate,
            @Param("endDate") LocalDate endDate);

    // Tìm hội viên theo giới tính
    List<Member> findByGender(Member.Gender gender);

    // Tìm hội viên theo độ tuổi
    @Query("SELECT m FROM Member m WHERE YEAR(CURRENT_DATE) - YEAR(m.dateOfBirth) BETWEEN :minAge AND :maxAge")
    List<Member> findMembersByAgeRange(@Param("minAge") int minAge, @Param("maxAge") int maxAge);

    // Thống kê hội viên mới theo tháng
    @Query("SELECT MONTH(m.createdAt) as month, COUNT(m) as count FROM Member m " +
            "WHERE YEAR(m.createdAt) = :year GROUP BY MONTH(m.createdAt) ORDER BY month")
    List<Object[]> getMemberStatisticsByMonth(@Param("year") int year);
}