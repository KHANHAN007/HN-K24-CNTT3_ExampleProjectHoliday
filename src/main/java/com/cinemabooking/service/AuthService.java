package com.cinemabooking.service;

import com.cinemabooking.exception.BusinessException;
import com.cinemabooking.model.AppUser;
import com.cinemabooking.model.UserToken;
import com.cinemabooking.model.UserTokenType;
import com.cinemabooking.dto.RegisterRequest;
import com.cinemabooking.repository.UserRepository;
import com.cinemabooking.repository.UserTokenRepository;
import jakarta.transaction.Transactional;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.validation.BindingResult;
import org.springframework.beans.factory.annotation.Value;

import java.security.SecureRandom;
import java.time.Duration;
import java.time.Instant;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

@Service
public class AuthService {
    private static final Duration VERIFY_EMAIL_TTL = Duration.ofHours(24);
    private static final Duration RESET_PASSWORD_TTL = Duration.ofHours(2);
    private static final SecureRandom SECURE_RANDOM = new SecureRandom();

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final UserTokenRepository userTokenRepository;
    private final MailService mailService;

    @Value("${app.base-url:http://localhost:8080}")
    private String baseUrl;

    public AuthService(UserRepository userRepository, PasswordEncoder passwordEncoder, UserTokenRepository userTokenRepository, MailService mailService) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
        this.userTokenRepository = userTokenRepository;
        this.mailService = mailService;
    }

    public void validateRegistration(RegisterRequest request, BindingResult bindingResult) {
        if (request.getEmail() != null && userRepository.existsByEmailIgnoreCase(request.getEmail())) {
            bindingResult.rejectValue("email", "email.exists", "Email đã được sử dụng");
        }
        if (!request.isPasswordConfirmed()) {
            bindingResult.rejectValue("confirmPassword", "password.mismatch", "Mật khẩu không khớp");
        }
    }

    @Transactional
    public AppUser register(RegisterRequest request, String returnUrl) {
        AppUser user = new AppUser();
        String fullName = request.getFullName();
        if (fullName == null || fullName.isBlank()) {
            fullName = ((request.getFirstName() == null ? "" : request.getFirstName()) + " " + (request.getLastName() == null ? "" : request.getLastName())).trim();
        }
        user.setFullName(fullName);
        user.setEmail(request.getEmail().trim().toLowerCase());
        user.setPhone(request.getPhone());
        user.setPassword(passwordEncoder.encode(request.getPassword()));
        user.setDateOfBirth(request.getDateOfBirth());
        user.setGender(request.getGender());
        user.setRole("ROLE_USER");
        user.setMembershipLevel("bronze");
        user.setPoints(0);
        user.setStatus("ACTIVE");
        user.setEmailVerified(false);
        AppUser saved = userRepository.save(user);
        sendVerificationEmail(saved, returnUrl);
        return saved;
    }

    @Transactional
    public boolean verifyEmailToken(String token) {
        if (token == null || token.isBlank()) {
            return false;
        }
        UserToken userToken = userTokenRepository.findByTokenAndTokenTypeAndUsedAtIsNull(token, UserTokenType.VERIFY_EMAIL)
            .orElse(null);
        if (userToken == null || isExpired(userToken)) {
            return false;
        }
        AppUser user = userToken.getUser();
        user.setEmailVerified(true);
        userRepository.save(user);
        userToken.setUsedAt(Instant.now());
        userTokenRepository.save(userToken);
        return true;
    }

    @Transactional
    public boolean verifyEmailOtp(String email, String otp) {
        if (email == null || email.isBlank() || otp == null || otp.isBlank()) {
            return false;
        }
        UserToken userToken = userTokenRepository.findTopByUserEmailIgnoreCaseAndTokenTypeAndUsedAtIsNullOrderByCreatedAtDesc(email.trim(), UserTokenType.VERIFY_EMAIL)
            .orElse(null);
        if (userToken == null || isExpired(userToken)) {
            return false;
        }
        if (!otp.trim().equals(userToken.getOtpCode())) {
            return false;
        }
        AppUser user = userToken.getUser();
        user.setEmailVerified(true);
        userRepository.save(user);
        userToken.setUsedAt(Instant.now());
        userTokenRepository.save(userToken);
        return true;
    }

    @Transactional
    public void requestPasswordReset(String email) {
        if (email == null || email.isBlank()) {
            return;
        }
        AppUser user = userRepository.findByEmailIgnoreCase(email.trim())
            .orElse(null);
        if (user == null) {
            return;
        }
        UserToken token = createToken(user, UserTokenType.PASSWORD_RESET, RESET_PASSWORD_TTL);
        Map<String, Object> variables = new HashMap<>();
        variables.put("name", user.getFullName() == null || user.getFullName().isBlank() ? user.getEmail() : user.getFullName());
        variables.put("otp", token.getOtpCode());
        variables.put("resetUrl", baseUrl + "/reset-password?token=" + token.getToken());
        variables.put("expiresHours", RESET_PASSWORD_TTL.toHours());
        mailService.sendTemplate(user.getEmail(), "Đặt lại mật khẩu", "email/reset-password", variables);
    }

    @Transactional
    public void resetPassword(String token, String newPassword) {
        if (token == null || token.isBlank()) {
            throw new BusinessException("Token đặt lại mật khẩu không hợp lệ");
        }
        UserToken userToken = userTokenRepository.findByTokenAndTokenTypeAndUsedAtIsNull(token.trim(), UserTokenType.PASSWORD_RESET)
            .orElseThrow(() -> new BusinessException("Token đặt lại mật khẩu không hợp lệ"));
        if (isExpired(userToken)) {
            throw new BusinessException("Token đặt lại mật khẩu đã hết hạn");
        }
        AppUser user = userToken.getUser();
        user.setPassword(passwordEncoder.encode(newPassword));
        userRepository.save(user);
        userToken.setUsedAt(Instant.now());
        userTokenRepository.save(userToken);
    }

    private void sendVerificationEmail(AppUser user, String returnUrl) {
        UserToken token = createToken(user, UserTokenType.VERIFY_EMAIL, VERIFY_EMAIL_TTL);
        Map<String, Object> variables = new HashMap<>();
        variables.put("name", user.getFullName() == null || user.getFullName().isBlank() ? user.getEmail() : user.getFullName());
        variables.put("otp", token.getOtpCode());
        variables.put("verifyUrl", baseUrl + "/verify-email?token=" + token.getToken());
        variables.put("expiresHours", VERIFY_EMAIL_TTL.toHours());
        variables.put("returnUrl", returnUrl == null ? "" : returnUrl);
        try {
            mailService.sendTemplate(user.getEmail(), "Xác nhận email", "email/verify-email", variables);
        } catch (RuntimeException ex) {
            throw new BusinessException("Không thể gửi email xác nhận. Vui lòng thử lại.");
        }
    }

    private UserToken createToken(AppUser user, UserTokenType type, Duration ttl) {
        UserToken token = new UserToken();
        token.setUser(user);
        token.setToken(UUID.randomUUID().toString());
        token.setOtpCode(generateOtp());
        token.setTokenType(type);
        token.setExpiresAt(Instant.now().plus(ttl));
        return userTokenRepository.save(token);
    }

    private boolean isExpired(UserToken token) {
        return token.getExpiresAt() != null && token.getExpiresAt().isBefore(Instant.now());
    }

    private String generateOtp() {
        int value = SECURE_RANDOM.nextInt(1_000_000);
        return String.format("%06d", value);
    }
}
