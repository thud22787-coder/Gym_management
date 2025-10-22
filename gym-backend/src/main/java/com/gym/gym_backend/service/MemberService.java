package com.gym.gym_backend.service;

import com.gym.gym_backend.entity.Member;
import com.gym.gym_backend.repository.MemberRepository;
// Loại bỏ import DTO
import com.gym.gym_backend.exception.ResourceNotFoundException;
import com.gym.gym_backend.exception.DuplicateResourceException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
@Transactional
public class MemberService {

    private final MemberRepository memberRepository;

    // Tạo hội viên mới
    public Member createMember(Member member) {
        log.info("Creating new member with code: {}", member.getMemberCode());

        // Kiểm tra mã hội viên đã tồn tại
        if (memberRepository.existsByMemberCode(member.getMemberCode())) {
            throw new DuplicateResourceException("Mã hội viên đã tồn tại: " + member.getMemberCode());
        }

        // Kiểm tra email đã tồn tại
        if (memberRepository.existsByEmail(member.getEmail())) {
            throw new DuplicateResourceException("Email đã được sử dụng: " + member.getEmail());
        }

        // Kiểm tra số điện thoại đã tồn tại
        if (memberRepository.existsByPhoneNumber(member.getPhoneNumber())) {
            throw new DuplicateResourceException("Số điện thoại đã được sử dụng: " + member.getPhoneNumber());
        }

        // Tạo mã hội viên tự động nếu chưa có
        if (member.getMemberCode() == null || member.getMemberCode().isEmpty()) {
            member.setMemberCode(generateMemberCode());
        }

        // Thiết lập trạng thái mặc định
        if (member.getStatus() == null) {
            member.setStatus(Member.MembershipStatus.ACTIVE);
        }

        Member savedMember = memberRepository.save(member);
        log.info("Successfully created member with ID: {}", savedMember.getId());
        return savedMember;
    }

    // Cập nhật thông tin hội viên
    public Member updateMember(Long id, Member memberDetails) {
        log.info("Updating member with ID: {}", id);

        Member existingMember = memberRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy hội viên với ID: " + id));

        // Kiểm tra email trùng lặp (ngoại trừ chính member đó)
        if (!existingMember.getEmail().equals(memberDetails.getEmail()) &&
                memberRepository.existsByEmail(memberDetails.getEmail())) {
            throw new DuplicateResourceException("Email đã được sử dụng: " + memberDetails.getEmail());
        }

        // Kiểm tra số điện thoại trùng lặp
        if (!existingMember.getPhoneNumber().equals(memberDetails.getPhoneNumber()) &&
                memberRepository.existsByPhoneNumber(memberDetails.getPhoneNumber())) {
            throw new DuplicateResourceException("Số điện thoại đã được sử dụng: " + memberDetails.getPhoneNumber());
        }

        // Cập nhật thông tin
        existingMember.setFullName(memberDetails.getFullName());
        existingMember.setEmail(memberDetails.getEmail());
        existingMember.setPhoneNumber(memberDetails.getPhoneNumber());
        existingMember.setDateOfBirth(memberDetails.getDateOfBirth());
        existingMember.setGender(memberDetails.getGender());
        existingMember.setAddress(memberDetails.getAddress());
        existingMember.setMembershipStartDate(memberDetails.getMembershipStartDate());
        existingMember.setMembershipEndDate(memberDetails.getMembershipEndDate());
        existingMember.setStatus(memberDetails.getStatus());
        existingMember.setMembershipPlan(memberDetails.getMembershipPlan());
        existingMember.setMembershipFee(memberDetails.getMembershipFee());
        existingMember.setNotes(memberDetails.getNotes());
        existingMember.setProfileImage(memberDetails.getProfileImage());
        existingMember.setUpdatedBy(memberDetails.getUpdatedBy());

        Member updatedMember = memberRepository.save(existingMember);
        log.info("Successfully updated member with ID: {}", id);
        return updatedMember;
    }

    // Tìm hội viên theo ID
    public Member getMemberById(Long id) {
        return memberRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy hội viên với ID: " + id));
    }

    // Tìm hội viên theo mã hội viên
    public Member getMemberByCode(String memberCode) {
        return memberRepository.findByMemberCode(memberCode)
                .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy hội viên với mã: " + memberCode));
    }

    // Lấy tất cả hội viên với phân trang
    @Transactional(readOnly = true)
    public Page<Member> getAllMembers(Pageable pageable) {
        return memberRepository.findAll(pageable);
    }

    // Tìm kiếm hội viên
    @Transactional(readOnly = true)
    public Page<Member> searchMembers(String keyword, Pageable pageable) {
        if (keyword == null || keyword.trim().isEmpty()) {
            return memberRepository.findAll(pageable);
        }
        return memberRepository.searchMembers(keyword.trim(), pageable);
    }

    // Tìm kiếm hội viên theo nhiều tiêu chí
    @Transactional(readOnly = true)
    public Page<Member> searchMembersByCriteria(
            String fullName, String email, String phoneNumber,
            Member.MembershipStatus status, String membershipPlan,
            Pageable pageable) {
        return memberRepository.findMembersByCriteria(
                fullName, email, phoneNumber, status, membershipPlan, pageable);
    }

    // Xóa hội viên
    public void deleteMember(Long id) {
        log.info("Deleting member with ID: {}", id);

        if (!memberRepository.existsById(id)) {
            throw new ResourceNotFoundException("Không tìm thấy hội viên với ID: " + id);
        }

        memberRepository.deleteById(id);
        log.info("Successfully deleted member with ID: {}", id);
    }

    // Gia hạn thành viên
    public Member extendMembership(Long id, LocalDate newEndDate, String updatedBy) {
        log.info("Extending membership for member ID: {} until {}", id, newEndDate);

        Member member = getMemberById(id);
        member.setMembershipEndDate(newEndDate);
        member.setStatus(Member.MembershipStatus.ACTIVE);
        member.setUpdatedBy(updatedBy);

        return memberRepository.save(member);
    }

    // Tạm ngừng thành viên
    public Member suspendMember(Long id, String reason, String updatedBy) {
        log.info("Suspending member with ID: {}", id);

        Member member = getMemberById(id);
        member.setStatus(Member.MembershipStatus.SUSPENDED);
        member.setNotes(member.getNotes() + "\n[Tạm ngừng] " + reason);
        member.setUpdatedBy(updatedBy);

        return memberRepository.save(member);
    }

    // Kích hoạt lại thành viên
    public Member activateMember(Long id, String updatedBy) {
        log.info("Activating member with ID: {}", id);

        Member member = getMemberById(id);
        member.setStatus(Member.MembershipStatus.ACTIVE);
        member.setUpdatedBy(updatedBy);

        return memberRepository.save(member);
    }

    // Lấy danh sách hội viên đang hoạt động
    @Transactional(readOnly = true)
    public List<Member> getActiveMembers() {
        return memberRepository.findActiveMembers();
    }

    // Lấy danh sách hội viên sắp hết hạn
    @Transactional(readOnly = true)
    public List<Member> getMembersExpiringWithin(int days) {
        LocalDate endDate = LocalDate.now().plusDays(days);
        return memberRepository.findMembersExpiringBefore(endDate);
    }

    // Lấy danh sách hội viên đã hết hạn
    @Transactional(readOnly = true)
    public List<Member> getExpiredMembers() {
        return memberRepository.findExpiredMembers();
    }

    // Cập nhật trạng thái hội viên hết hạn (chạy định kỳ)
    public void updateExpiredMembersStatus() {
        log.info("Updating expired members status");

        List<Member> expiredMembers = getExpiredMembers().stream()
                .filter(member -> member.getStatus() == Member.MembershipStatus.ACTIVE)
                .collect(Collectors.toList());

        expiredMembers.forEach(member -> {
            member.setStatus(Member.MembershipStatus.EXPIRED);
            member.setUpdatedBy("SYSTEM");
        });

        memberRepository.saveAll(expiredMembers);
        log.info("Updated {} expired members", expiredMembers.size());
    }

    // Thống kê hội viên
    @Transactional(readOnly = true)
    public MemberStatistics getMemberStatistics() {
        long totalMembers = memberRepository.count();
        long activeMembers = memberRepository.countActiveMembers();
        long expiredMembers = memberRepository.countByStatus(Member.MembershipStatus.EXPIRED);
        long suspendedMembers = memberRepository.countByStatus(Member.MembershipStatus.SUSPENDED);

        return new MemberStatistics(totalMembers, activeMembers, expiredMembers, suspendedMembers);
    }

    // Tạo mã hội viên tự động
    private String generateMemberCode() {
        String prefix = "MB";
        String datePart = LocalDate.now().toString().replace("-", "").substring(2); // YYMMDD
        long count = memberRepository.count() + 1;
        String numberPart = String.format("%04d", count);

        return prefix + datePart + numberPart;
    }

    // Lớp thống kê hội viên
    public static class MemberStatistics {
        private final long totalMembers;
        private final long activeMembers;
        private final long expiredMembers;
        private final long suspendedMembers;

        public MemberStatistics(long totalMembers, long activeMembers, long expiredMembers, long suspendedMembers) {
            this.totalMembers = totalMembers;
            this.activeMembers = activeMembers;
            this.expiredMembers = expiredMembers;
            this.suspendedMembers = suspendedMembers;
        }

        // Getters
        public long getTotalMembers() {
            return totalMembers;
        }

        public long getActiveMembers() {
            return activeMembers;
        }

        public long getExpiredMembers() {
            return expiredMembers;
        }

        public long getSuspendedMembers() {
            return suspendedMembers;
        }

        public double getActivePercentage() {
            return totalMembers > 0 ? (double) activeMembers / totalMembers * 100 : 0;
        }
    }
}
