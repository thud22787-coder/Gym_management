package com.gym.gym_backend.controller;

import com.gym.gym_backend.entity.Member;
import com.gym.gym_backend.service.MemberService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import jakarta.validation.Valid;
import java.time.LocalDate;
import java.util.List;

// Lớp ApiResponse đơn giản
class ApiResponse<T> {
    private boolean success;
    private String message;
    private T data;
    private long timestamp;

    public ApiResponse(boolean success, String message, T data) {
        this.success = success;
        this.message = message;
        this.data = data;
        this.timestamp = System.currentTimeMillis();
    }

    // Getters and Setters
    public boolean isSuccess() {
        return success;
    }

    public void setSuccess(boolean success) {
        this.success = success;
    }

    public String getMessage() {
        return message;
    }

    public void setMessage(String message) {
        this.message = message;
    }

    public T getData() {
        return data;
    }

    public void setData(T data) {
        this.data = data;
    }

    public long getTimestamp() {
        return timestamp;
    }

    public void setTimestamp(long timestamp) {
        this.timestamp = timestamp;
    }
}

@RestController
@RequestMapping("/api/members")
@CrossOrigin(origins = "*")
public class MemberController {

    @Autowired
    private MemberService memberService;

    // Tạo hội viên mới
    @PostMapping
    public ResponseEntity<ApiResponse<Member>> createMember(@Valid @RequestBody Member member) {
        try {
            Member createdMember = memberService.createMember(member);
            ApiResponse<Member> response = new ApiResponse<>(
                    true,
                    "Tạo hội viên thành công",
                    createdMember);
            return new ResponseEntity<>(response, HttpStatus.CREATED);

        } catch (Exception e) {
            ApiResponse<Member> response = new ApiResponse<>(
                    false,
                    "Lỗi tạo hội viên: " + e.getMessage(),
                    null);
            return new ResponseEntity<>(response, HttpStatus.BAD_REQUEST);
        }
    }

    // Lấy tất cả hội viên với phân trang
    @GetMapping
    public ResponseEntity<ApiResponse<Page<Member>>> getAllMembers(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(defaultValue = "id") String sortBy,
            @RequestParam(defaultValue = "desc") String sortDir) {

        try {
            Sort sort = sortDir.equalsIgnoreCase("desc") ? Sort.by(sortBy).descending() : Sort.by(sortBy).ascending();

            Pageable pageable = PageRequest.of(page, size, sort);
            Page<Member> members = memberService.getAllMembers(pageable);

            ApiResponse<Page<Member>> response = new ApiResponse<>(
                    true,
                    "Lấy danh sách hội viên thành công",
                    members);
            return ResponseEntity.ok(response);

        } catch (Exception e) {
            ApiResponse<Page<Member>> response = new ApiResponse<>(
                    false,
                    "Lỗi lấy danh sách hội viên: " + e.getMessage(),
                    null);
            return new ResponseEntity<>(response, HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }

    // Lấy thông tin hội viên theo ID
    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<Member>> getMemberById(@PathVariable Long id) {
        try {
            Member member = memberService.getMemberById(id);
            ApiResponse<Member> response = new ApiResponse<>(
                    true,
                    "Lấy thông tin hội viên thành công",
                    member);
            return ResponseEntity.ok(response);

        } catch (Exception e) {
            ApiResponse<Member> response = new ApiResponse<>(
                    false,
                    "Không tìm thấy hội viên: " + e.getMessage(),
                    null);
            return new ResponseEntity<>(response, HttpStatus.NOT_FOUND);
        }
    }

    // Lấy thông tin hội viên theo mã hội viên
    @GetMapping("/code/{memberCode}")
    public ResponseEntity<ApiResponse<Member>> getMemberByCode(@PathVariable String memberCode) {
        try {
            Member member = memberService.getMemberByCode(memberCode);
            ApiResponse<Member> response = new ApiResponse<>(
                    true,
                    "Lấy thông tin hội viên thành công",
                    member);
            return ResponseEntity.ok(response);

        } catch (Exception e) {
            ApiResponse<Member> response = new ApiResponse<>(
                    false,
                    "Không tìm thấy hội viên: " + e.getMessage(),
                    null);
            return new ResponseEntity<>(response, HttpStatus.NOT_FOUND);
        }
    }

    // Cập nhật thông tin hội viên
    @PutMapping("/{id}")
    public ResponseEntity<ApiResponse<Member>> updateMember(
            @PathVariable Long id,
            @Valid @RequestBody Member memberDetails) {

        try {
            Member updatedMember = memberService.updateMember(id, memberDetails);
            ApiResponse<Member> response = new ApiResponse<>(
                    true,
                    "Cập nhật thông tin hội viên thành công",
                    updatedMember);
            return ResponseEntity.ok(response);

        } catch (Exception e) {
            ApiResponse<Member> response = new ApiResponse<>(
                    false,
                    "Lỗi cập nhật hội viên: " + e.getMessage(),
                    null);
            return new ResponseEntity<>(response, HttpStatus.BAD_REQUEST);
        }
    }

    // Xóa hội viên
    @DeleteMapping("/{id}")
    public ResponseEntity<ApiResponse<String>> deleteMember(@PathVariable Long id) {
        try {
            memberService.deleteMember(id);
            ApiResponse<String> response = new ApiResponse<>(
                    true,
                    "Xóa hội viên thành công",
                    null);
            return ResponseEntity.ok(response);

        } catch (Exception e) {
            ApiResponse<String> response = new ApiResponse<>(
                    false,
                    "Lỗi xóa hội viên: " + e.getMessage(),
                    null);
            return new ResponseEntity<>(response, HttpStatus.NOT_FOUND);
        }
    }

    // Tìm kiếm hội viên
    @GetMapping("/search")
    public ResponseEntity<ApiResponse<Page<Member>>> searchMembers(
            @RequestParam(required = false) String keyword,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(defaultValue = "id") String sortBy,
            @RequestParam(defaultValue = "desc") String sortDir) {

        try {
            Sort sort = sortDir.equalsIgnoreCase("desc") ? Sort.by(sortBy).descending() : Sort.by(sortBy).ascending();

            Pageable pageable = PageRequest.of(page, size, sort);
            Page<Member> members = memberService.searchMembers(keyword, pageable);

            ApiResponse<Page<Member>> response = new ApiResponse<>(
                    true,
                    "Tìm kiếm hội viên thành công",
                    members);
            return ResponseEntity.ok(response);

        } catch (Exception e) {
            ApiResponse<Page<Member>> response = new ApiResponse<>(
                    false,
                    "Lỗi tìm kiếm hội viên: " + e.getMessage(),
                    null);
            return new ResponseEntity<>(response, HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }

    // Tìm kiếm hội viên theo nhiều tiêu chí
    @GetMapping("/search/advanced")
    public ResponseEntity<ApiResponse<Page<Member>>> searchMembersByCriteria(
            @RequestParam(required = false) String fullName,
            @RequestParam(required = false) String email,
            @RequestParam(required = false) String phoneNumber,
            @RequestParam(required = false) String status,
            @RequestParam(required = false) String membershipPlan,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(defaultValue = "id") String sortBy,
            @RequestParam(defaultValue = "desc") String sortDir) {

        try {
            Sort sort = sortDir.equalsIgnoreCase("desc") ? Sort.by(sortBy).descending() : Sort.by(sortBy).ascending();

            Pageable pageable = PageRequest.of(page, size, sort);

            Member.MembershipStatus memberStatus = null;
            if (status != null && !status.isEmpty()) {
                try {
                    memberStatus = Member.MembershipStatus.valueOf(status.toUpperCase());
                } catch (IllegalArgumentException e) {
                    System.out.println("Invalid status value: " + status);
                }
            }

            Page<Member> members = memberService.searchMembersByCriteria(
                    fullName, email, phoneNumber, memberStatus, membershipPlan, pageable);

            ApiResponse<Page<Member>> response = new ApiResponse<>(
                    true,
                    "Tìm kiếm nâng cao thành công",
                    members);
            return ResponseEntity.ok(response);

        } catch (Exception e) {
            ApiResponse<Page<Member>> response = new ApiResponse<>(
                    false,
                    "Lỗi tìm kiếm nâng cao: " + e.getMessage(),
                    null);
            return new ResponseEntity<>(response, HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }

    // Gia hạn thành viên
    @PutMapping("/{id}/extend")
    public ResponseEntity<ApiResponse<Member>> extendMembership(
            @PathVariable Long id,
            @RequestParam String newEndDate,
            @RequestParam(required = false) String updatedBy) {

        try {
            LocalDate endDate = LocalDate.parse(newEndDate);
            Member member = memberService.extendMembership(id, endDate, updatedBy);
            ApiResponse<Member> response = new ApiResponse<>(
                    true,
                    "Gia hạn thành viên thành công",
                    member);
            return ResponseEntity.ok(response);

        } catch (Exception e) {
            ApiResponse<Member> response = new ApiResponse<>(
                    false,
                    "Lỗi gia hạn thành viên: " + e.getMessage(),
                    null);
            return new ResponseEntity<>(response, HttpStatus.BAD_REQUEST);
        }
    }

    // Tạm ngừng thành viên
    @PutMapping("/{id}/suspend")
    public ResponseEntity<ApiResponse<Member>> suspendMember(
            @PathVariable Long id,
            @RequestParam String reason,
            @RequestParam(required = false) String updatedBy) {

        try {
            Member member = memberService.suspendMember(id, reason, updatedBy);
            ApiResponse<Member> response = new ApiResponse<>(
                    true,
                    "Tạm ngừng thành viên thành công",
                    member);
            return ResponseEntity.ok(response);

        } catch (Exception e) {
            ApiResponse<Member> response = new ApiResponse<>(
                    false,
                    "Lỗi tạm ngừng thành viên: " + e.getMessage(),
                    null);
            return new ResponseEntity<>(response, HttpStatus.BAD_REQUEST);
        }
    }

    // Kích hoạt lại thành viên
    @PutMapping("/{id}/activate")
    public ResponseEntity<ApiResponse<Member>> activateMember(
            @PathVariable Long id,
            @RequestParam(required = false) String updatedBy) {

        try {
            Member member = memberService.activateMember(id, updatedBy);
            ApiResponse<Member> response = new ApiResponse<>(
                    true,
                    "Kích hoạt thành viên thành công",
                    member);
            return ResponseEntity.ok(response);

        } catch (Exception e) {
            ApiResponse<Member> response = new ApiResponse<>(
                    false,
                    "Lỗi kích hoạt thành viên: " + e.getMessage(),
                    null);
            return new ResponseEntity<>(response, HttpStatus.BAD_REQUEST);
        }
    }

    // Lấy danh sách hội viên đang hoạt động
    @GetMapping("/active")
    public ResponseEntity<ApiResponse<List<Member>>> getActiveMembers() {
        try {
            List<Member> activeMembers = memberService.getActiveMembers();
            ApiResponse<List<Member>> response = new ApiResponse<>(
                    true,
                    "Lấy danh sách hội viên đang hoạt động thành công",
                    activeMembers);
            return ResponseEntity.ok(response);

        } catch (Exception e) {
            ApiResponse<List<Member>> response = new ApiResponse<>(
                    false,
                    "Lỗi lấy danh sách hội viên đang hoạt động: " + e.getMessage(),
                    null);
            return new ResponseEntity<>(response, HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }

    // Lấy danh sách hội viên sắp hết hạn
    @GetMapping("/expiring")
    public ResponseEntity<ApiResponse<List<Member>>> getMembersExpiringWithin(
            @RequestParam(defaultValue = "30") int days) {

        try {
            List<Member> expiringMembers = memberService.getMembersExpiringWithin(days);
            ApiResponse<List<Member>> response = new ApiResponse<>(
                    true,
                    "Lấy danh sách hội viên sắp hết hạn thành công",
                    expiringMembers);
            return ResponseEntity.ok(response);

        } catch (Exception e) {
            ApiResponse<List<Member>> response = new ApiResponse<>(
                    false,
                    "Lỗi lấy danh sách hội viên sắp hết hạn: " + e.getMessage(),
                    null);
            return new ResponseEntity<>(response, HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }

    // Lấy danh sách hội viên đã hết hạn
    @GetMapping("/expired")
    public ResponseEntity<ApiResponse<List<Member>>> getExpiredMembers() {
        try {
            List<Member> expiredMembers = memberService.getExpiredMembers();
            ApiResponse<List<Member>> response = new ApiResponse<>(
                    true,
                    "Lấy danh sách hội viên đã hết hạn thành công",
                    expiredMembers);
            return ResponseEntity.ok(response);

        } catch (Exception e) {
            ApiResponse<List<Member>> response = new ApiResponse<>(
                    false,
                    "Lỗi lấy danh sách hội viên đã hết hạn: " + e.getMessage(),
                    null);
            return new ResponseEntity<>(response, HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }

    // Lấy thống kê hội viên
    @GetMapping("/statistics")
    public ResponseEntity<ApiResponse<MemberService.MemberStatistics>> getMemberStatistics() {
        try {
            MemberService.MemberStatistics statistics = memberService.getMemberStatistics();
            ApiResponse<MemberService.MemberStatistics> response = new ApiResponse<>(
                    true,
                    "Lấy thống kê hội viên thành công",
                    statistics);
            return ResponseEntity.ok(response);

        } catch (Exception e) {
            ApiResponse<MemberService.MemberStatistics> response = new ApiResponse<>(
                    false,
                    "Lỗi lấy thống kê hội viên: " + e.getMessage(),
                    null);
            return new ResponseEntity<>(response, HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }
}