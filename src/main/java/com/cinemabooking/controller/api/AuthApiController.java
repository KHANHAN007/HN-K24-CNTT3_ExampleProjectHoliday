package com.cinemabooking.controller.api;

import com.cinemabooking.dto.RegisterRequest;
import com.cinemabooking.model.AppUser;
import com.cinemabooking.repository.UserRepository;
import com.cinemabooking.security.JwtService;
import com.cinemabooking.service.AuthService;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import java.time.LocalDate;
import java.util.Map;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.validation.BeanPropertyBindingResult;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

@RestController
@RequestMapping("/api/auth")
public class AuthApiController {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;
    private final AuthService authService;

    public AuthApiController(
        UserRepository userRepository,
        PasswordEncoder passwordEncoder,
        JwtService jwtService,
        AuthService authService
    ) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
        this.jwtService = jwtService;
        this.authService = authService;
    }

    @PostMapping("/login")
    public Map<String, Object> login(@Valid @RequestBody LoginPayload payload) {
        AppUser user = userRepository.findByEmailIgnoreCase(payload.email())
            .orElseThrow(() -> new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Email hoặc mật khẩu không đúng"));
        if (!passwordEncoder.matches(payload.password(), user.getPassword())) {
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Email hoặc mật khẩu không đúng");
        }
        if (!"ACTIVE".equalsIgnoreCase(user.getStatus())) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Tài khoản không hoạt động");
        }
        if (!user.isEmailVerified()) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Vui lòng xác nhận email trước khi đăng nhập");
        }
        return authResponse(user, "Đăng nhập thành công");
    }

    @PostMapping("/register")
    @ResponseStatus(HttpStatus.CREATED)
    public Map<String, Object> register(@Valid @RequestBody RegisterPayload payload) {
        RegisterRequest request = new RegisterRequest();
        request.setEmail(payload.email());
        request.setPassword(payload.password());
        request.setConfirmPassword(payload.password());
        request.setFullName(payload.fullName());
        String[] parts = splitName(payload.fullName());
        request.setFirstName(parts[0]);
        request.setLastName(parts[1]);
        request.setPhone(payload.phone());
        request.setDateOfBirth(payload.dateOfBirth());
        request.setGender(payload.gender());

        BindingResult bindingResult = new BeanPropertyBindingResult(request, "registerRequest");
        authService.validateRegistration(request, bindingResult);
        if (bindingResult.hasErrors()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, bindingResult.getAllErrors().get(0).getDefaultMessage());
        }
        AppUser user = authService.register(request, null);
        return Map.of(
            "user", ApiMapper.user(user),
            "message", "Đăng ký thành công. Vui lòng kiểm tra email để xác nhận tài khoản."
        );
    }

    @PostMapping("/logout")
    public Map<String, String> logout() {
        return Map.of("message", "Đăng xuất thành công");
    }

    @PostMapping("/refresh-token")
    public Map<String, String> refreshToken(Authentication authentication) {
        AppUser user = currentUser(authentication);
        return Map.of("token", jwtService.generateToken(user.getEmail(), user.getRole()));
    }

    @GetMapping("/me")
    public Map<String, Object> me(Authentication authentication) {
        return ApiMapper.user(currentUser(authentication));
    }

    @PostMapping("/verify-email")
    public Map<String, String> verifyEmail(@RequestBody VerifyPayload payload) {
        boolean verified = authService.verifyEmailOtp(payload.email(), payload.otp());
        if (!verified) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "OTP không hợp lệ hoặc đã hết hạn");
        }
        return Map.of("message", "Xác nhận email thành công");
    }

    @GetMapping("/verify-email")
    public Map<String, Object> verifyEmailToken(@RequestParam String token) {
        boolean verified = authService.verifyEmailToken(token);
        if (!verified) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Token xác nhận không hợp lệ hoặc đã hết hạn");
        }
        return Map.of("success", true, "message", "Xác nhận email thành công");
    }

    @PostMapping("/resend-otp")
    public Map<String, String> resendOtp() {
        return Map.of("message", "Vui lòng đăng ký lại nếu mã xác nhận đã hết hạn");
    }

    @PostMapping("/forgot-password")
    public Map<String, String> forgotPassword(@RequestBody ForgotPasswordPayload payload) {
        authService.requestPasswordReset(payload.email());
        return Map.of("message", "Nếu email tồn tại, hệ thống đã gửi hướng dẫn đặt lại mật khẩu");
    }

    @PostMapping("/reset-password")
    public Map<String, String> resetPassword(@RequestBody ResetPasswordPayload payload) {
        authService.resetPassword(payload.token(), payload.password());
        return Map.of("message", "Đặt lại mật khẩu thành công");
    }

    private Map<String, Object> authResponse(AppUser user, String message) {
        return Map.of(
            "user", ApiMapper.user(user),
            "token", jwtService.generateToken(user.getEmail(), user.getRole()),
            "message", message
        );
    }

    private AppUser currentUser(Authentication authentication) {
        if (authentication == null || !authentication.isAuthenticated()) {
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Vui lòng đăng nhập");
        }
        return userRepository.findByEmailIgnoreCase(authentication.getName())
            .orElseThrow(() -> new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Vui lòng đăng nhập"));
    }

    private String[] splitName(String fullName) {
        String normalized = fullName == null || fullName.isBlank() ? "Người dùng" : fullName.trim();
        int space = normalized.indexOf(' ');
        if (space < 0) {
            return new String[] {normalized, normalized};
        }
        return new String[] {normalized.substring(0, space), normalized.substring(space + 1).trim()};
    }

    public record LoginPayload(@Email @NotBlank String email, @NotBlank String password) {
    }

    public record RegisterPayload(
        @Email @NotBlank String email,
        @NotBlank String password,
        String fullName,
        String phone,
        LocalDate dateOfBirth,
        String gender
    ) {
    }

    public record VerifyPayload(String email, String otp) {
    }

    public record ForgotPasswordPayload(String email) {
    }

    public record ResetPasswordPayload(String token, String password) {
    }
}
