package com.cinemabooking.controller;

import com.cinemabooking.dto.LoginRequest;
import com.cinemabooking.dto.RegisterRequest;
import com.cinemabooking.dto.ForgotPasswordRequest;
import com.cinemabooking.dto.ResetPasswordRequest;
import com.cinemabooking.dto.VerifyOtpRequest;
import com.cinemabooking.exception.BusinessException;
import com.cinemabooking.service.AuthService;
import jakarta.validation.Valid;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
public class AuthController {

    private final AuthService authService;

    public AuthController(AuthService authService) {
        this.authService = authService;
    }

    @GetMapping("/login")
    public String login(@RequestParam(required = false) String returnUrl, Model model) {
        if (!model.containsAttribute("loginRequest")) {
            model.addAttribute("loginRequest", new LoginRequest());
        }
        model.addAttribute("returnUrl", returnUrl == null ? "" : returnUrl);
        return "auth/login";
    }

    @GetMapping("/account-status")
    public String accountStatus(
        @RequestParam(required = false) String reason,
        @RequestParam(required = false) String email,
        Model model
    ) {
        boolean locked = "locked".equalsIgnoreCase(reason);
        boolean unverified = "unverified".equalsIgnoreCase(reason);
        model.addAttribute("email", email == null ? "" : email);
        model.addAttribute("title", locked
            ? "Tài khoản đã bị khóa"
            : (unverified ? "Tài khoản chưa xác nhận email" : "Tài khoản đã ngừng hoạt động"));
        model.addAttribute("message", locked
            ? "Tài khoản của bạn hiện đang bị khóa và không thể đăng nhập."
            : (unverified
                ? "Vui lòng xác nhận email để kích hoạt tài khoản của bạn."
                : "Tài khoản của bạn hiện đã bị ngừng hoạt động và không thể đăng nhập."));
        model.addAttribute("supportEmail", "admin@ncccinema.com");
        return "auth/account-status";
    }

    @PostMapping("/login")
    public String login(
        @Valid @ModelAttribute("loginRequest") LoginRequest loginRequest,
        BindingResult bindingResult,
        @RequestParam(required = false) String returnUrl,
        Model model
    ) {
        if (bindingResult.hasErrors()) {
            model.addAttribute("returnUrl", returnUrl == null ? "" : returnUrl);
            return "auth/login";
        }
        model.addAttribute("returnUrl", returnUrl == null ? "" : returnUrl);
        return "forward:/perform-login";
    }

    @GetMapping("/register")
    public String register(@RequestParam(required = false) String returnUrl, Model model) {
        if (!model.containsAttribute("registerRequest")) {
            model.addAttribute("registerRequest", new RegisterRequest());
        }
        model.addAttribute("returnUrl", returnUrl == null ? "" : returnUrl);
        return "auth/register";
    }

    @PostMapping("/register")
    public String register(
        @Valid @ModelAttribute("registerRequest") RegisterRequest registerRequest,
        BindingResult bindingResult,
        @RequestParam(required = false) String returnUrl,
        Model model,
        RedirectAttributes redirectAttributes
    ) {
        authService.validateRegistration(registerRequest, bindingResult);
        if (bindingResult.hasErrors()) {
            model.addAttribute("returnUrl", returnUrl == null ? "" : returnUrl);
            return "auth/register";
        }
        try {
            authService.register(registerRequest, returnUrl);
        } catch (BusinessException ex) {
            bindingResult.reject("register.invalid", ex.getMessage());
            model.addAttribute("returnUrl", returnUrl == null ? "" : returnUrl);
            return "auth/register";
        }
        redirectAttributes.addAttribute("email", registerRequest.getEmail());
        if (returnUrl != null && !returnUrl.isBlank()) {
            redirectAttributes.addAttribute("returnUrl", returnUrl);
        }
        return "redirect:/verify-email/otp";
    }

    @GetMapping("/check-email")
    public String checkEmail(
        @RequestParam(required = false) String email,
        @RequestParam(required = false) String returnUrl,
        Model model
    ) {
        model.addAttribute("email", email == null || email.isBlank() ? "email của bạn" : email);
        model.addAttribute("returnUrl", returnUrl == null ? "" : returnUrl);
        return "auth/check-email";
    }

    @GetMapping("/verify-email")
    public String verifyEmail(
        @RequestParam(required = false) String token,
        @RequestParam(required = false) String returnUrl,
        Model model
    ) {
        boolean validToken = authService.verifyEmailToken(token);
        model.addAttribute("verificationSuccess", validToken);
        model.addAttribute(
            "verificationMessage",
            validToken ? "Tài khoản của bạn đã được xác nhận." : "Token xác nhận không hợp lệ hoặc đã hết hạn"
        );
        model.addAttribute("returnUrl", returnUrl == null ? "" : returnUrl);
        return "auth/verify-email";
    }

    @GetMapping("/verify-email/otp")
    public String verifyEmailOtp(@RequestParam(required = false) String email, Model model) {
        if (!model.containsAttribute("verifyOtpRequest")) {
            VerifyOtpRequest request = new VerifyOtpRequest();
            request.setEmail(email);
            model.addAttribute("verifyOtpRequest", request);
        }
        return "auth/verify-otp";
    }

    @PostMapping("/verify-email/otp")
    public String verifyEmailOtp(
        @Valid @ModelAttribute("verifyOtpRequest") VerifyOtpRequest request,
        BindingResult bindingResult,
        Model model
    ) {
        if (bindingResult.hasErrors()) {
            return "auth/verify-otp";
        }
        boolean verified = authService.verifyEmailOtp(request.getEmail(), request.getOtp());
        model.addAttribute("verificationSuccess", verified);
        model.addAttribute(
            "verificationMessage",
            verified ? "Tài khoản của bạn đã được xác nhận." : "Mã OTP không hợp lệ hoặc đã hết hạn"
        );
        model.addAttribute("returnUrl", "");
        return "auth/verify-email";
    }

    @GetMapping("/forgot-password")
    public String forgotPassword(@RequestParam(required = false) String email, Model model) {
        if (!model.containsAttribute("forgotPasswordRequest")) {
            ForgotPasswordRequest request = new ForgotPasswordRequest();
            request.setEmail(email);
            model.addAttribute("forgotPasswordRequest", request);
        }
        return "auth/forgot-password";
    }

    @PostMapping("/forgot-password")
    public String forgotPassword(
        @Valid @ModelAttribute("forgotPasswordRequest") ForgotPasswordRequest request,
        BindingResult bindingResult,
        RedirectAttributes redirectAttributes
    ) {
        if (bindingResult.hasErrors()) {
            return "auth/forgot-password";
        }
        authService.requestPasswordReset(request.getEmail());
        redirectAttributes.addFlashAttribute("resetEmailSent", true);
        return "redirect:/forgot-password";
    }

    @GetMapping("/reset-password")
    public String resetPassword(@RequestParam(required = false) String token, Model model) {
        if (!model.containsAttribute("resetPasswordRequest")) {
            ResetPasswordRequest request = new ResetPasswordRequest();
            request.setToken(token == null ? "" : token);
            model.addAttribute("resetPasswordRequest", request);
        }
        return "auth/reset-password";
    }

    @PostMapping("/reset-password")
    public String resetPassword(
        @Valid @ModelAttribute("resetPasswordRequest") ResetPasswordRequest request,
        BindingResult bindingResult,
        RedirectAttributes redirectAttributes
    ) {
        if (bindingResult.hasErrors()) {
            return "auth/reset-password";
        }
        try {
            authService.resetPassword(request.getToken(), request.getPassword());
        } catch (BusinessException ex) {
            bindingResult.reject("reset.invalid", ex.getMessage());
            return "auth/reset-password";
        }
        redirectAttributes.addFlashAttribute("resetSuccess", true);
        return "redirect:/login?resetSuccess";
    }
}
