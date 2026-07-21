package com.cinemabooking.controller;

import com.cinemabooking.model.AppUser;
import com.cinemabooking.exception.BusinessException;
import com.cinemabooking.service.UserService;
import jakarta.persistence.EntityNotFoundException;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.Authentication;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.net.URI;
import java.time.LocalDate;

@ControllerAdvice
public class GlobalModelAdvice {

    private final UserService userService;

    public GlobalModelAdvice(UserService userService) {
        this.userService = userService;
    }

    @ModelAttribute("appName")
    public String appName() {
        return "NCC Cinema";
    }

    @ModelAttribute("currentUser")
    public AppUser currentUser(Authentication authentication) {
        return userService.getCurrentUser(authentication);
    }

    @ModelAttribute("currentUri")
    public String currentUri(HttpServletRequest request) {
        return request.getRequestURI();
    }

    @ModelAttribute("today")
    public LocalDate today() {
        return LocalDate.now();
    }

    @ExceptionHandler(EntityNotFoundException.class)
    @ResponseStatus(HttpStatus.NOT_FOUND)
    public String handleEntityNotFound(EntityNotFoundException ex, HttpServletRequest request, Model model) {
        model.addAttribute("errorTitle", "Không tìm thấy dữ liệu");
        model.addAttribute("errorMessage", ex.getMessage());
        model.addAttribute("requestPath", request.getRequestURI());
        return "error/404";
    }

    @ExceptionHandler(AccessDeniedException.class)
    @ResponseStatus(HttpStatus.FORBIDDEN)
    public String handleAccessDenied(AccessDeniedException ex, Model model) {
        model.addAttribute("message", "Bạn không có quyền truy cập trang này.");
        return "error/403";
    }

    @ExceptionHandler(BusinessException.class)
    public String handleBusinessException(
        BusinessException ex,
        RedirectAttributes redirectAttributes,
        HttpServletRequest request
    ) {
        redirectAttributes.addFlashAttribute("errorMessage", ex.getMessage());
        String referer = request.getHeader("Referer");
        if (referer == null || referer.isBlank()) {
            return "redirect:/admin/dashboard";
        }
        String redirectPath = toInternalRedirectPath(referer);
        return "redirect:" + redirectPath;
    }

    private String toInternalRedirectPath(String referer) {
        try {
            URI uri = URI.create(referer);
            String path = uri.getPath();
            if (path != null && path.startsWith("/")) {
                String query = uri.getQuery();
                return query == null ? path : path + "?" + query;
            }
        } catch (IllegalArgumentException ignored) {
            if (referer.startsWith("/") && !referer.startsWith("//") && !referer.contains("\\")) {
                return referer;
            }
        }
        return "/admin/dashboard";
    }
}
