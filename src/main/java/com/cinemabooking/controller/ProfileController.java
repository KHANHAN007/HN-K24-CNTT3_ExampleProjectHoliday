package com.cinemabooking.controller;

import com.cinemabooking.model.AppUser;
import com.cinemabooking.model.Booking;
import com.cinemabooking.service.BookingService;
import com.cinemabooking.service.UserService;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
public class ProfileController {

    private final UserService userService;
    private final BookingService bookingService;

    public ProfileController(UserService userService, BookingService bookingService) {
        this.userService = userService;
        this.bookingService = bookingService;
    }

    @GetMapping({"/profile", "/my-bookings"})
    public String profile(Authentication authentication, Model model) {
        AppUser user = userService.getCurrentUser(authentication);
        model.addAttribute("user", user);
        model.addAttribute("bookings", bookingService.findByUser(user));
        return "user/profile";
    }

    @GetMapping("/user/bookings")
    public String bookings(Authentication authentication, Model model) {
        return profile(authentication, model);
    }

    @GetMapping("/user/bookings/{id}")
    public String bookingDetail(@PathVariable Long id, Authentication authentication, Model model) {
        AppUser user = userService.getCurrentUser(authentication);
        Booking booking = bookingService.getBookingDetailForUser(id, user);
        model.addAttribute("user", user);
        model.addAttribute("booking", booking);
        return "user/booking-detail";
    }

    @PostMapping("/user/bookings/{id}/cancel")
    public String cancelBooking(@PathVariable Long id, Authentication authentication, RedirectAttributes redirectAttributes) {
        AppUser user = userService.getCurrentUser(authentication);
        try {
            bookingService.cancelBooking(id, user);
            redirectAttributes.addFlashAttribute("successMessage", "Hủy vé thành công");
        } catch (AccessDeniedException ex) {
            throw ex;
        } catch (IllegalArgumentException ex) {
            redirectAttributes.addFlashAttribute("errorMessage", ex.getMessage());
        }
        return "redirect:/user/bookings/" + id;
    }
}
