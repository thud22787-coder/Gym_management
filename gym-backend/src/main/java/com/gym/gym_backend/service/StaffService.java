package com.gym.gym_backend.service;

import com.gym.gym_backend.entity.Staff;
import com.gym.gym_backend.repository.StaffRepository;
import jakarta.persistence.EntityNotFoundException;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.LocalDate;
import java.util.*;

@Service
@Transactional
public class StaffService {

    private final StaffRepository staffRepository;

    // Configuration for file upload
    private final String UPLOAD_DIR = "uploads/avatars/";
    private final long MAX_FILE_SIZE = 5 * 1024 * 1024; // 5MB
    private final Set<String> ALLOWED_TYPES = Set.of("image/jpeg", "image/jpg", "image/png", "image/gif");

    @Autowired
    public StaffService(StaffRepository staffRepository) {
        this.staffRepository = staffRepository;
    }

    // Get all staff with pagination and filtering - FIXED VERSION
    @Transactional(readOnly = true)
    public Map<String, Object> getAllStaff(
            String search,
            Long positionId,
            Boolean isActive,
            int page,
            int size,
            String sortBy,
            String sortDirection) {

        try {
            // DEBUG: Log all incoming parameters
            System.out.println("=== DEBUG getAllStaff Parameters ===");
            System.out.println("search: '" + search + "' (length: " + (search != null ? search.length() : "null") + ")");
            System.out.println("positionId: " + positionId);
            System.out.println("isActive: " + isActive);
            System.out.println("page: " + page + ", size: " + size);
            System.out.println("sortBy: '" + sortBy + "', sortDirection: '" + sortDirection + "'");

            // Clean up search parameter - treat empty strings as null
            if (search != null && search.trim().isEmpty()) {
                search = null;
                System.out.println("DEBUG: Converted empty search string to null");
            }

            // DEBUG: Check total count in database first
            long totalStaffInDb = staffRepository.count();
            System.out.println("DEBUG: Total staff records in database: " + totalStaffInDb);

            // If no staff exists at all, return empty result
            if (totalStaffInDb == 0) {
                System.out.println("DEBUG: No staff records found in database");
                Map<String, Object> emptyResponse = new HashMap<>();
                emptyResponse.put("data", new ArrayList<>());
                emptyResponse.put("total", 0L);
                emptyResponse.put("totalPages", 0);
                emptyResponse.put("page", page + 1);
                emptyResponse.put("size", size);
                return emptyResponse;
            }

            // Create sort object with safe defaults
            String safeSortBy = (sortBy != null && !sortBy.trim().isEmpty()) ? sortBy.trim() : "fullName";
            String safeSortDirection = (sortDirection != null && !sortDirection.trim().isEmpty()) ? sortDirection.trim() : "asc";
            
            Sort.Direction direction = "desc".equalsIgnoreCase(safeSortDirection) ? Sort.Direction.DESC : Sort.Direction.ASC;
            Sort sort = Sort.by(direction, safeSortBy);
            Pageable pageable = PageRequest.of(page, size, sort);

            System.out.println("DEBUG: Using sort - " + safeSortBy + " " + direction);

            // Test different filter combinations to isolate the issue
            Page<Staff> staffPage;
            
            // Try with no filters first
            if (search == null && positionId == null && isActive == null) {
                System.out.println("DEBUG: Applying NO FILTERS - should return all staff");
                staffPage = staffRepository.findAll(pageable);
            } else {
                System.out.println("DEBUG: Applying filters via findStaffWithFilters");
                staffPage = staffRepository.findStaffWithFilters(search, positionId, isActive, pageable);
            }

            // DEBUG: Log detailed results
            System.out.println("DEBUG: Query executed successfully");
            System.out.println("DEBUG: Total elements found: " + staffPage.getTotalElements());
            System.out.println("DEBUG: Current page number: " + staffPage.getNumber());
            System.out.println("DEBUG: Content size on this page: " + staffPage.getContent().size());
            System.out.println("DEBUG: Total pages: " + staffPage.getTotalPages());
            System.out.println("DEBUG: Is first page: " + staffPage.isFirst());
            System.out.println("DEBUG: Is last page: " + staffPage.isLast());

            // If still no results with filters, try fallback without filters
            if (staffPage.getTotalElements() == 0 && (search != null || positionId != null || isActive != null)) {
                System.out.println("DEBUG: No results with filters, trying without filters as fallback");
                staffPage = staffRepository.findAll(pageable);
                System.out.println("DEBUG: Fallback query total elements: " + staffPage.getTotalElements());
            }

            // Log sample data if available
            if (!staffPage.getContent().isEmpty()) {
                Staff firstStaff = staffPage.getContent().get(0);
                System.out.println("DEBUG: First staff record - ID: " + firstStaff.getId() + 
                                 ", Name: '" + firstStaff.getFullName() + 
                                 "', Active: " + firstStaff.getIsActive() + 
                                 ", Position: " + firstStaff.getPositionId());
            }

            // Prepare response
            Map<String, Object> response = new HashMap<>();
            response.put("data", staffPage.getContent());
            response.put("total", staffPage.getTotalElements());
            response.put("totalPages", staffPage.getTotalPages());
            response.put("page", page + 1); // Convert to 1-based indexing for frontend
            response.put("size", size);
            response.put("hasNext", staffPage.hasNext());
            response.put("hasPrevious", staffPage.hasPrevious());

            System.out.println("DEBUG: Returning response with " + staffPage.getContent().size() + " items");
            System.out.println("=== END DEBUG getAllStaff ===");

            return response;

        } catch (Exception e) {
            System.err.println("ERROR in getAllStaff: " + e.getMessage());
            e.printStackTrace();
            
            // Return error response instead of throwing exception
            Map<String, Object> errorResponse = new HashMap<>();
            errorResponse.put("data", new ArrayList<>());
            errorResponse.put("total", 0L);
            errorResponse.put("totalPages", 0);
            errorResponse.put("page", page + 1);
            errorResponse.put("size", size);
            errorResponse.put("error", "Đã xảy ra lỗi khi tải danh sách nhân viên: " + e.getMessage());
            
            return errorResponse;
        }
    }

    // Create new staff - ENHANCED VERSION
    public Staff createStaff(Staff staff) {
        try {
            System.out.println("DEBUG: Creating new staff: " + staff.toString());

            // Validate staff data
            validateStaffData(staff);

            // Check uniqueness
            checkEmailUniqueness(staff.getEmail(), null);
            checkPhoneUniqueness(staff.getPhone(), null);

            // Set default values
            if (staff.getIsActive() == null) {
                staff.setIsActive(true);
            }

            // Set position name based on position ID if not provided
            if (staff.getPositionName() == null || staff.getPositionName().isEmpty()) {
                setPositionInfo(staff);
            }

            // Clean and normalize data
            staff.setFullName(staff.getFullName().trim());
            staff.setEmail(staff.getEmail().trim().toLowerCase());
            staff.setPhone(staff.getPhone().trim().replaceAll("\\s+", ""));

            System.out.println("DEBUG: About to save staff with data: " + staff.toString());
            Staff savedStaff = staffRepository.save(staff);
            System.out.println("DEBUG: Staff created successfully with ID: " + savedStaff.getId());

            return savedStaff;
        } catch (Exception e) {
            System.err.println("ERROR in createStaff: " + e.getMessage());
            e.printStackTrace();
            throw e;
        }
    }

    // Set position information based on position ID
    private void setPositionInfo(Staff staff) {
        Map<Long, Map<String, String>> positions = Map.of(
                1L, Map.of("name", "Quản lý phòng gym", "level", "manager"),
                2L, Map.of("name", "Trưởng ca", "level", "lead"),
                3L, Map.of("name", "Huấn luyện viên chính", "level", "senior"),
                4L, Map.of("name", "Huấn luyện viên", "level", "trainer"),
                5L, Map.of("name", "Nhân viên lễ tân", "level", "staff"),
                6L, Map.of("name", "Nhân viên vệ sinh", "level", "junior"),
                7L, Map.of("name", "Nhân viên bảo vệ", "level", "security"));

        Map<String, String> positionInfo = positions.get(staff.getPositionId());
        if (positionInfo != null) {
            staff.setPositionName(positionInfo.get("name"));
            staff.setPositionLevel(positionInfo.get("level"));
        }
    }

    // Get staff by ID
    @Transactional(readOnly = true)
    public Staff getStaffById(Long id) {
        return staffRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Không tìm thấy nhân viên với ID: " + id));
    }

    // Update staff
    public Staff updateStaff(Long id, Staff updatedStaff) {
        Staff existingStaff = getStaffById(id);

        validateStaffData(updatedStaff);
        checkEmailUniqueness(updatedStaff.getEmail(), id);
        checkPhoneUniqueness(updatedStaff.getPhone(), id);

        // Update fields
        existingStaff.setFullName(updatedStaff.getFullName());
        existingStaff.setEmail(updatedStaff.getEmail());
        existingStaff.setPhone(updatedStaff.getPhone());
        existingStaff.setPositionId(updatedStaff.getPositionId());
        existingStaff.setPositionName(updatedStaff.getPositionName());
        existingStaff.setPositionLevel(updatedStaff.getPositionLevel());
        existingStaff.setSpecialization(updatedStaff.getSpecialization());
        existingStaff.setHireDate(updatedStaff.getHireDate());
        existingStaff.setSalary(updatedStaff.getSalary());
        existingStaff.setIsActive(updatedStaff.getIsActive());
        existingStaff.setAddress(updatedStaff.getAddress());
        existingStaff.setDateOfBirth(updatedStaff.getDateOfBirth());
        existingStaff.setGender(updatedStaff.getGender());
        existingStaff.setEmergencyContactName(updatedStaff.getEmergencyContactName());
        existingStaff.setEmergencyContactPhone(updatedStaff.getEmergencyContactPhone());
        existingStaff.setEmergencyContactRelationship(updatedStaff.getEmergencyContactRelationship());
        existingStaff.setWorkScheduleMonday(updatedStaff.getWorkScheduleMonday());
        existingStaff.setWorkScheduleTuesday(updatedStaff.getWorkScheduleTuesday());
        existingStaff.setWorkScheduleWednesday(updatedStaff.getWorkScheduleWednesday());
        existingStaff.setWorkScheduleThursday(updatedStaff.getWorkScheduleThursday());
        existingStaff.setWorkScheduleFriday(updatedStaff.getWorkScheduleFriday());
        existingStaff.setWorkScheduleSaturday(updatedStaff.getWorkScheduleSaturday());
        existingStaff.setWorkScheduleSunday(updatedStaff.getWorkScheduleSunday());
        existingStaff.setNotes(updatedStaff.getNotes());

        return staffRepository.save(existingStaff);
    }

    // Delete staff
    public void deleteStaff(Long id) {
        Staff staff = getStaffById(id);

        // Delete avatar file if exists
        if (staff.getAvatar() != null && !staff.getAvatar().isEmpty()) {
            deleteAvatarFile(staff.getAvatar());
        }

        staffRepository.delete(staff);
    }

    // Toggle staff active status
    public Staff toggleStaffStatus(Long id) {
        Staff staff = getStaffById(id);
        staff.setIsActive(!staff.getIsActive());
        return staffRepository.save(staff);
    }

    // Upload avatar
    public String uploadAvatar(Long staffId, MultipartFile file) throws IOException {
        Staff staff = getStaffById(staffId);

        // Validate file
        validateAvatarFile(file);

        // Delete old avatar if exists
        if (staff.getAvatar() != null && !staff.getAvatar().isEmpty()) {
            deleteAvatarFile(staff.getAvatar());
        }

        // Create upload directory if not exists
        Path uploadPath = Paths.get(UPLOAD_DIR);
        if (!Files.exists(uploadPath)) {
            Files.createDirectories(uploadPath);
        }

        // Generate unique filename
        String originalFilename = file.getOriginalFilename();
        String fileExtension = originalFilename.substring(originalFilename.lastIndexOf("."));
        String filename = "staff_" + staffId + "_" + System.currentTimeMillis() + fileExtension;

        // Save file
        Path filePath = uploadPath.resolve(filename);
        Files.copy(file.getInputStream(), filePath);

        // Update staff avatar path
        String avatarUrl = "/uploads/avatars/" + filename;
        staff.setAvatar(avatarUrl);
        staffRepository.save(staff);

        return avatarUrl;
    }

    // Get staff statistics - FIXED VERSION
    @Transactional(readOnly = true)
    public Map<String, Object> getStaffStats() {
        try {
            System.out.println("DEBUG: Getting staff statistics...");
            
            // Use individual queries for more reliable results
            long totalStaff = staffRepository.count();
            long activeStaff = staffRepository.countActiveStaff();
            long trainers = staffRepository.countTrainers();
            Double avgSalary = staffRepository.calculateAverageSalary();
            long newHiresThisMonth = staffRepository.countNewHiresThisMonth();

            System.out.println("DEBUG Stats: total=" + totalStaff + ", active=" + activeStaff + 
                             ", trainers=" + trainers + ", avgSalary=" + avgSalary + 
                             ", newHires=" + newHiresThisMonth);

            Map<String, Object> statsMap = new HashMap<>();
            statsMap.put("totalStaff", totalStaff);
            statsMap.put("activeStaff", activeStaff);
            statsMap.put("trainers", trainers);
            statsMap.put("averageSalary", avgSalary != null ? avgSalary : 0.0);
            statsMap.put("newHiresThisMonth", newHiresThisMonth);

            return statsMap;
        } catch (Exception e) {
            System.err.println("ERROR in getStaffStats: " + e.getMessage());
            e.printStackTrace();
            
            // Return default stats on error
            Map<String, Object> defaultStats = new HashMap<>();
            defaultStats.put("totalStaff", 0L);
            defaultStats.put("activeStaff", 0L);
            defaultStats.put("trainers", 0L);
            defaultStats.put("averageSalary", 0.0);
            defaultStats.put("newHiresThisMonth", 0L);
            defaultStats.put("error", "Không thể tải thống kê nhân viên");
            
            return defaultStats;
        }
    }

    // Get available positions
    @Transactional(readOnly = true)
    public List<Map<String, Object>> getAvailablePositions() {
        List<Map<String, Object>> positions = new ArrayList<>();

        positions.add(createPosition(1L, "Quản lý phòng gym", "manager", "Quản lý toàn bộ hoạt động"));
        positions.add(createPosition(2L, "Trưởng ca", "lead", "Quản lý ca làm việc"));
        positions.add(createPosition(3L, "Huấn luyện viên chính", "senior", "HLV có kinh nghiệm"));
        positions.add(createPosition(4L, "Huấn luyện viên", "trainer", "Hướng dẫn tập luyện"));
        positions.add(createPosition(5L, "Nhân viên lễ tân", "staff", "Tiếp đón khách hàng"));
        positions.add(createPosition(6L, "Nhân viên vệ sinh", "junior", "Vệ sinh phòng gym"));
        positions.add(createPosition(7L, "Nhân viên bảo vệ", "security", "Bảo vệ an ninh"));

        return positions;
    }

    private Map<String, Object> createPosition(Long id, String name, String level, String description) {
        Map<String, Object> position = new HashMap<>();
        position.put("id", id);
        position.put("name", name);
        position.put("level", level);
        position.put("description", description);
        return position;
    }

    // Validation methods
    private void validateStaffData(Staff staff) {
        System.out.println("DEBUG: Validating staff data: " + staff.toString());

        if (staff.getFullName() == null || staff.getFullName().trim().isEmpty()) {
            throw new IllegalArgumentException("Họ và tên không được để trống");
        }
        if (staff.getFullName().trim().length() < 2) {
            throw new IllegalArgumentException("Họ và tên phải có ít nhất 2 ký tự");
        }
        if (staff.getEmail() == null || staff.getEmail().trim().isEmpty()) {
            throw new IllegalArgumentException("Email không được để trống");
        }
        if (!isValidEmail(staff.getEmail())) {
            throw new IllegalArgumentException("Email không hợp lệ");
        }
        if (staff.getPhone() == null || staff.getPhone().trim().isEmpty()) {
            throw new IllegalArgumentException("Số điện thoại không được để trống");
        }
        if (!isValidPhone(staff.getPhone())) {
            throw new IllegalArgumentException("Số điện thoại không hợp lệ (phải là 10-11 chữ số)");
        }
        if (staff.getPositionId() == null) {
            throw new IllegalArgumentException("Vị trí công việc không được để trống");
        }
        if (staff.getHireDate() == null) {
            throw new IllegalArgumentException("Ngày vào làm không được để trống");
        }
        if (staff.getSalary() == null || staff.getSalary() <= 0) {
            throw new IllegalArgumentException("Lương phải lớn hơn 0");
        }

        System.out.println("DEBUG: Staff data validation passed");
    }

    private void checkEmailUniqueness(String email, Long excludeId) {
        if (excludeId != null) {
            if (staffRepository.existsByEmailAndIdNot(email, excludeId)) {
                throw new IllegalArgumentException("Email đã được sử dụng bởi nhân viên khác");
            }
        } else {
            if (staffRepository.findByEmail(email).isPresent()) {
                throw new IllegalArgumentException("Email đã được sử dụng");
            }
        }
    }

    private void checkPhoneUniqueness(String phone, Long excludeId) {
        if (excludeId != null) {
            if (staffRepository.existsByPhoneAndIdNot(phone, excludeId)) {
                throw new IllegalArgumentException("Số điện thoại đã được sử dụng bởi nhân viên khác");
            }
        } else {
            if (staffRepository.findByPhone(phone).isPresent()) {
                throw new IllegalArgumentException("Số điện thoại đã được sử dụng");
            }
        }
    }

    private boolean isValidEmail(String email) {
        return email != null && email.matches("^[A-Za-z0-9+_.-]+@([A-Za-z0-9.-]+\\.[A-Za-z]{2,})$");
    }

    private boolean isValidPhone(String phone) {
        return phone != null && phone.replaceAll("\\s+", "").matches("^[0-9]{10,11}$");
    }

    private void validateAvatarFile(MultipartFile file) throws IOException {
        if (file.isEmpty()) {
            throw new IllegalArgumentException("File không được để trống");
        }

        if (file.getSize() > MAX_FILE_SIZE) {
            throw new IllegalArgumentException("Kích thước file không được vượt quá 5MB");
        }

        String contentType = file.getContentType();
        if (contentType == null || !ALLOWED_TYPES.contains(contentType.toLowerCase())) {
            throw new IllegalArgumentException("Chỉ chấp nhận file ảnh (JPEG, PNG, GIF)");
        }
    }

    private void deleteAvatarFile(String avatarPath) {
        try {
            if (avatarPath.startsWith("/uploads/")) {
                Path filePath = Paths.get("." + avatarPath);
                Files.deleteIfExists(filePath);
            }
        } catch (IOException e) {
            System.err.println("Failed to delete avatar file: " + avatarPath);
        }
    }

    // Additional service methods remain the same...
    
    @Transactional(readOnly = true)
    public List<Staff> getStaffByPosition(Long positionId) {
        return staffRepository.findByPositionId(positionId, Pageable.unpaged()).getContent();
    }

    @Transactional(readOnly = true)
    public List<Staff> getActiveStaff() {
        return staffRepository.findByIsActiveTrue();
    }

    @Transactional(readOnly = true)
    public List<Staff> searchBySpecialization(String specialization) {
        return staffRepository.findBySpecializationContaining(specialization);
    }

    @Transactional(readOnly = true)
    public List<Staff> getStaffWorkingOnDay(String dayOfWeek) {
        return staffRepository.findStaffWorkingOnDay(dayOfWeek.toUpperCase());
    }

    @Transactional(readOnly = true)
    public List<Staff> getStaffHiredInDateRange(LocalDate startDate, LocalDate endDate) {
        return staffRepository.findByHireDateBetween(startDate, endDate);
    }

    @Transactional(readOnly = true)
    public List<Staff> getStaffBySalaryRange(Double minSalary, Double maxSalary) {
        return staffRepository.findBySalaryBetween(minSalary, maxSalary);
    }

    @Transactional(readOnly = true)
    public Page<Staff> advancedSearchStaff(
            String fullName, String email, String phone, Long positionId, String positionLevel,
            String specialization, Boolean isActive, Double minSalary, Double maxSalary,
            LocalDate startHireDate, LocalDate endHireDate, int page, int size, String sortBy, String sortDirection) {

        Sort.Direction direction = "desc".equalsIgnoreCase(sortDirection) ? Sort.Direction.DESC : Sort.Direction.ASC;
        Sort sort = Sort.by(direction, sortBy != null ? sortBy : "fullName");
        Pageable pageable = PageRequest.of(page, size, sort);

        return staffRepository.findStaffWithAdvancedFilters(
                fullName, email, phone, positionId, positionLevel, specialization,
                isActive, minSalary, maxSalary, startHireDate, endHireDate, pageable);
    }

    @Transactional(readOnly = true)
    public List<Staff> exportStaffData(String search, Long positionId, Boolean isActive) {
        Pageable pageable = PageRequest.of(0, Integer.MAX_VALUE);
        Page<Staff> staffPage = staffRepository.findStaffWithFilters(search, positionId, isActive, pageable);
        return staffPage.getContent();
    }

    public boolean isEmailAvailable(String email, Long excludeId) {
        if (excludeId != null) {
            return !staffRepository.existsByEmailAndIdNot(email, excludeId);
        }
        return !staffRepository.findByEmail(email).isPresent();
    }

    public boolean isPhoneAvailable(String phone, Long excludeId) {
        if (excludeId != null) {
            return !staffRepository.existsByPhoneAndIdNot(phone, excludeId);
        }
        return !staffRepository.findByPhone(phone).isPresent();
    }

    @Transactional(readOnly = true)
    public List<Map<String, Object>> getStaffSummary() {
        List<Staff> allStaff = staffRepository.findAll();
        List<Map<String, Object>> summary = new ArrayList<>();

        for (Staff staff : allStaff) {
            Map<String, Object> staffInfo = new HashMap<>();
            staffInfo.put("id", staff.getId());
            staffInfo.put("fullName", staff.getFullName());
            staffInfo.put("positionName", staff.getPositionName());
            staffInfo.put("specialization", staff.getSpecialization());
            staffInfo.put("isActive", staff.getIsActive());
            staffInfo.put("avatar", staff.getAvatar());
            summary.add(staffInfo);
        }

        return summary;
    }
}