package com.gym.gym_backend.controller;

import com.gym.gym_backend.entity.Staff;
import java.util.ArrayList;
import com.gym.gym_backend.service.StaffService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.OutputStreamWriter;
import java.io.PrintWriter;
import java.time.LocalDate;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/staff")
@CrossOrigin(origins = { "http://localhost:4200", "http://localhost:3000" }, maxAge = 3600, allowCredentials = "true")
public class StaffController {

    private final StaffService staffService;

    @Autowired
    public StaffController(StaffService staffService) {
        this.staffService = staffService;
    }

    // Get all staff with pagination and filtering
    @GetMapping
    public ResponseEntity<Map<String, Object>> getAllStaff(
            @RequestParam(required = false) String search,
            @RequestParam(required = false) Long positionId,
            @RequestParam(required = false) Boolean isActive,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size,
            @RequestParam(defaultValue = "fullName") String sortBy,
            @RequestParam(defaultValue = "asc") String sortDirection) {

        try {
            Map<String, Object> result = staffService.getAllStaff(
                    search, positionId, isActive, page, size, sortBy, sortDirection);
            return ResponseEntity.ok(result);
        } catch (Exception e) {
            System.err.println("Error in getAllStaff: " + e.getMessage());
            e.printStackTrace();
            Map<String, Object> errorResponse = new HashMap<>();
            errorResponse.put("error", "Không thể tải danh sách nhân viên: " + e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(errorResponse);
        }
    }

    // Get staff by ID
    @GetMapping("/{id}")
    public ResponseEntity<Object> getStaffById(@PathVariable Long id) {
        try {
            Staff staff = staffService.getStaffById(id);
            return ResponseEntity.ok(staff);
        } catch (Exception e) {
            System.err.println("Error in getStaffById: " + e.getMessage());
            Map<String, String> errorResponse = new HashMap<>();
            errorResponse.put("error", e.getMessage());
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(errorResponse);
        }
    }

    // Create new staff - FIXED VERSION
    @PostMapping
    public ResponseEntity<Object> createStaff(@Valid @RequestBody Staff staff) {
        try {
            System.out.println("DEBUG: Received staff data: " + staff.toString());

            // Set default values if not provided
            if (staff.getIsActive() == null) {
                staff.setIsActive(true);
            }

            // Validate required fields manually for better error messages
            if (staff.getFullName() == null || staff.getFullName().trim().isEmpty()) {
                Map<String, String> errorResponse = new HashMap<>();
                errorResponse.put("error", "Họ và tên không được để trống");
                return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(errorResponse);
            }

            if (staff.getEmail() == null || staff.getEmail().trim().isEmpty()) {
                Map<String, String> errorResponse = new HashMap<>();
                errorResponse.put("error", "Email không được để trống");
                return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(errorResponse);
            }

            if (staff.getPhone() == null || staff.getPhone().trim().isEmpty()) {
                Map<String, String> errorResponse = new HashMap<>();
                errorResponse.put("error", "Số điện thoại không được để trống");
                return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(errorResponse);
            }

            if (staff.getPositionId() == null) {
                Map<String, String> errorResponse = new HashMap<>();
                errorResponse.put("error", "Vị trí công việc không được để trống");
                return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(errorResponse);
            }

            if (staff.getHireDate() == null) {
                Map<String, String> errorResponse = new HashMap<>();
                errorResponse.put("error", "Ngày vào làm không được để trống");
                return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(errorResponse);
            }

            if (staff.getSalary() == null || staff.getSalary() <= 0) {
                Map<String, String> errorResponse = new HashMap<>();
                errorResponse.put("error", "Lương phải lớn hơn 0");
                return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(errorResponse);
            }

            Staff createdStaff = staffService.createStaff(staff);
            System.out.println("DEBUG: Staff created successfully with ID: " + createdStaff.getId());

            return ResponseEntity.status(HttpStatus.CREATED).body(createdStaff);
        } catch (IllegalArgumentException e) {
            System.err.println("Validation error in createStaff: " + e.getMessage());
            Map<String, String> errorResponse = new HashMap<>();
            errorResponse.put("error", e.getMessage());
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(errorResponse);
        } catch (Exception e) {
            System.err.println("Unexpected error in createStaff: " + e.getMessage());
            e.printStackTrace();
            Map<String, String> errorResponse = new HashMap<>();
            errorResponse.put("error", "Không thể tạo nhân viên mới: " + e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(errorResponse);
        }
    }

    // Update staff
    @PutMapping("/{id}")
    public ResponseEntity<Object> updateStaff(@PathVariable Long id, @Valid @RequestBody Staff staff) {
        try {
            System.out.println("DEBUG: Updating staff with ID: " + id);
            Staff updatedStaff = staffService.updateStaff(id, staff);
            return ResponseEntity.ok(updatedStaff);
        } catch (IllegalArgumentException e) {
            System.err.println("Validation error in updateStaff: " + e.getMessage());
            Map<String, String> errorResponse = new HashMap<>();
            errorResponse.put("error", e.getMessage());
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(errorResponse);
        } catch (Exception e) {
            System.err.println("Error in updateStaff: " + e.getMessage());
            e.printStackTrace();
            Map<String, String> errorResponse = new HashMap<>();
            errorResponse.put("error", "Không thể cập nhật nhân viên: " + e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(errorResponse);
        }
    }

    // Delete staff
    @DeleteMapping("/{id}")
    public ResponseEntity<Object> deleteStaff(@PathVariable Long id) {
        try {
            staffService.deleteStaff(id);
            Map<String, String> response = new HashMap<>();
            response.put("message", "Nhân viên đã được xóa thành công");
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            System.err.println("Error in deleteStaff: " + e.getMessage());
            Map<String, String> errorResponse = new HashMap<>();
            errorResponse.put("error", "Không thể xóa nhân viên: " + e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(errorResponse);
        }
    }

    // Toggle staff active status
    @PatchMapping("/{id}/toggle-status")
    public ResponseEntity<Object> toggleStaffStatus(@PathVariable Long id) {
        try {
            Staff updatedStaff = staffService.toggleStaffStatus(id);
            return ResponseEntity.ok(updatedStaff);
        } catch (Exception e) {
            Map<String, String> errorResponse = new HashMap<>();
            errorResponse.put("error", "Không thể thay đổi trạng thái nhân viên: " + e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(errorResponse);
        }
    }

    // Upload avatar
    @PostMapping("/{id}/avatar")
    public ResponseEntity<Object> uploadAvatar(@PathVariable Long id, @RequestParam("file") MultipartFile file) {
        try {
            String avatarUrl = staffService.uploadAvatar(id, file);
            Map<String, String> response = new HashMap<>();
            response.put("message", "Avatar đã được tải lên thành công");
            response.put("avatarUrl", avatarUrl);
            return ResponseEntity.ok(response);
        } catch (IllegalArgumentException e) {
            Map<String, String> errorResponse = new HashMap<>();
            errorResponse.put("error", e.getMessage());
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(errorResponse);
        } catch (IOException e) {
            Map<String, String> errorResponse = new HashMap<>();
            errorResponse.put("error", "Không thể tải lên file: " + e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(errorResponse);
        } catch (Exception e) {
            Map<String, String> errorResponse = new HashMap<>();
            errorResponse.put("error", "Đã xảy ra lỗi khi tải lên avatar: " + e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(errorResponse);
        }
    }

    // Get staff statistics
    @GetMapping("/stats")
    public ResponseEntity<Object> getStaffStats() {
        try {
            Map<String, Object> stats = staffService.getStaffStats();
            return ResponseEntity.ok(stats);
        } catch (Exception e) {
            Map<String, String> errorResponse = new HashMap<>();
            errorResponse.put("error", "Không thể tải thống kê nhân viên: " + e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(errorResponse);
        }
    }

    // Get available positions
    @GetMapping("/positions")
    public ResponseEntity<Object> getAvailablePositions() {
        try {
            List<Map<String, Object>> positions = staffService.getAvailablePositions();
            return ResponseEntity.ok(positions);
        } catch (Exception e) {
            Map<String, String> errorResponse = new HashMap<>();
            errorResponse.put("error", "Không thể tải danh sách vị trí: " + e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(errorResponse);
        }
    }

    // Rest of the methods remain the same...

    // Test endpoint to check if server is running
    @GetMapping("/test")
    public ResponseEntity<Object> testEndpoint() {
        Map<String, Object> response = new HashMap<>();
        response.put("status", "Server is running");
        response.put("timestamp", System.currentTimeMillis());
        return ResponseEntity.ok(response);
    }

    // Utility method for CSV escaping
    private String escapeCSV(String value) {
        if (value == null)
            return "";
        if (value.contains(",") || value.contains("\"") || value.contains("\n")) {
            return "\"" + value.replace("\"", "\"\"") + "\"";
        }
        return value;
    }

    // Exception handlers
    @ExceptionHandler(IllegalArgumentException.class)
    public ResponseEntity<Map<String, String>> handleIllegalArgumentException(IllegalArgumentException e) {
        Map<String, String> errorResponse = new HashMap<>();
        errorResponse.put("error", e.getMessage());
        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(errorResponse);
    }

    @ExceptionHandler(Exception.class)
    public ResponseEntity<Map<String, String>> handleGenericException(Exception e) {
        System.err.println("Unhandled exception: " + e.getMessage());
        e.printStackTrace();
        Map<String, String> errorResponse = new HashMap<>();
        errorResponse.put("error", "Đã xảy ra lỗi không mong muốn: " + e.getMessage());
        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(errorResponse);
    }
}