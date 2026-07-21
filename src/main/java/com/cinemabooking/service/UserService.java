package com.cinemabooking.service;

import com.cinemabooking.model.AppUser;
import com.cinemabooking.dto.AdminUserForm;
import com.cinemabooking.exception.BusinessException;
import com.cinemabooking.repository.BookingRepository;
import com.cinemabooking.repository.PaymentRepository;
import com.cinemabooking.repository.UserRepository;
import jakarta.persistence.EntityNotFoundException;
import jakarta.transaction.Transactional;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class UserService {

    private final UserRepository userRepository;
    private final BookingRepository bookingRepository;
    private final PaymentRepository paymentRepository;

    public UserService(
        UserRepository userRepository,
        BookingRepository bookingRepository,
        PaymentRepository paymentRepository
    ) {
        this.userRepository = userRepository;
        this.bookingRepository = bookingRepository;
        this.paymentRepository = paymentRepository;
    }

    public AppUser getCurrentUser(Authentication authentication) {
        if (authentication == null || !authentication.isAuthenticated()) {
            return null;
        }
        return userRepository.findByEmailIgnoreCase(authentication.getName()).orElse(null);
    }

    public long countUsers() {
        return userRepository.count();
    }

    public long countAll() {
        return countUsers();
    }

    public List<AppUser> findAll() {
        return userRepository.findAll();
    }

    public Page<AppUser> searchAdmin(String query, String role, String status, String membershipLevel, Pageable pageable) {
        return userRepository.searchAdmin(query, role, status, membershipLevel, pageable);
    }

    public AppUser get(Long id) {
        return userRepository.findById(id)
            .orElseThrow(() -> new EntityNotFoundException("Không tìm thấy người dùng"));
    }

    @Transactional
    public AppUser updateFromAdmin(AdminUserForm form, Authentication authentication) {
        AppUser user = get(form.getId());
        boolean editingCurrentUser = authentication != null && user.getEmail().equalsIgnoreCase(authentication.getName());
        if (editingCurrentUser && !"ROLE_ADMIN".equals(form.getRole())) {
            throw new BusinessException("Không thể tự hạ quyền admin của tài khoản đang đăng nhập.");
        }
        if (editingCurrentUser && !"ACTIVE".equals(form.getStatus())) {
            throw new BusinessException("Không thể tự khóa hoặc vô hiệu hóa tài khoản đang đăng nhập.");
        }
        user.setFullName(blankToNull(form.getFullName()));
        user.setPhone(blankToNull(form.getPhone()));
        user.setRole(form.getRole());
        user.setMembershipLevel(blankToNull(form.getMembershipLevel()));
        user.setStatus(form.getStatus());
        return userRepository.save(user);
    }

    public AdminUserForm toForm(AppUser user) {
        AdminUserForm form = new AdminUserForm();
        form.setId(user.getId());
        form.setFullName(user.getFullName());
        form.setPhone(user.getPhone());
        form.setRole(normalizeRole(user.getRole()));
        form.setMembershipLevel(user.getMembershipLevel());
        form.setStatus(normalizeStatus(user.getStatus()));
        return form;
    }

    @Transactional
    public String deleteOrDisable(Long id, Authentication authentication) {
        AppUser user = userRepository.findById(id)
            .orElseThrow(() -> new EntityNotFoundException("Không tìm thấy người dùng"));
        if (authentication != null && user.getEmail().equalsIgnoreCase(authentication.getName())) {
            throw new BusinessException("Không thể xóa hoặc khóa chính tài khoản admin đang đăng nhập.");
        }
        if (bookingRepository.existsByUserId(id) || paymentRepository.existsByBookingUserId(id)) {
            user.setStatus("INACTIVE");
            userRepository.save(user);
            return "Người dùng đã có booking/thanh toán nên không xóa cứng. Tài khoản đã được chuyển sang trạng thái ngừng hoạt động.";
        }
        userRepository.delete(user);
        return "Xóa người dùng thành công";
    }

    private String normalizeRole(String role) {
        if (role == null || role.isBlank()) {
            return "ROLE_USER";
        }
        String value = role.trim().toUpperCase();
        return value.startsWith("ROLE_") ? value : "ROLE_" + value;
    }

    private String normalizeStatus(String status) {
        if (status == null || status.isBlank()) {
            return "ACTIVE";
        }
        return status.trim().toUpperCase();
    }

    private String blankToNull(String value) {
        return value == null || value.isBlank() ? null : value.trim();
    }
}
