package com.cinemabooking.controller;

import com.cinemabooking.model.AppUser;
import com.cinemabooking.model.Booking;
import com.cinemabooking.model.Showtime;
import com.cinemabooking.dto.BookingSession;
import com.cinemabooking.dto.PaymentMethodForm;
import com.cinemabooking.dto.SeatSelectionForm;
import com.cinemabooking.dto.SeatView;
import com.cinemabooking.service.*;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpSession;
import jakarta.validation.Valid;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.math.BigDecimal;
import java.security.Principal;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Controller
public class BookingController {

    private static final String BOOKING_SESSION_KEY = "bookingSession";
    private static final String VNPAY_TXN_REF_KEY = "vnpayTxnRef";

    private final ShowtimeService showtimeService;
    private final BookingService bookingService;
    private final UserService userService;
    private final VnpayPendingPaymentService vnpayPendingPaymentService;
    private final VnpayService vnpayService;

    public BookingController(
        ShowtimeService showtimeService,
        BookingService bookingService,
        UserService userService,
        VnpayPendingPaymentService vnpayPendingPaymentService,
        VnpayService vnpayService
    ) {
        this.showtimeService = showtimeService;
        this.bookingService = bookingService;
        this.userService = userService;
        this.vnpayPendingPaymentService = vnpayPendingPaymentService;
        this.vnpayService = vnpayService;
    }

    @GetMapping({"/booking/{showtimeId}", "/showtimes/{showtimeId}/seats"})
    public String booking(@PathVariable Long showtimeId, Model model) {
        Showtime showtime = showtimeService.get(showtimeId);
        List<SeatView> seats = showtimeService.buildSeatMap(showtime);
        Map<String, List<SeatView>> seatsByRow = seats.stream()
            .collect(Collectors.groupingBy(SeatView::row, java.util.LinkedHashMap::new, Collectors.toList()));
        model.addAttribute("showtime", showtime);
        model.addAttribute("movie", showtime.getMovie());
        model.addAttribute("cinema", showtime.getTheater());
        model.addAttribute("seatsByRow", seatsByRow);
        if (!model.containsAttribute("seatSelectionForm")) {
            model.addAttribute("seatSelectionForm", new SeatSelectionForm());
        }
        return "user/booking";
    }

    @PostMapping("/booking/{showtimeId}/payment")
    public String preparePayment(
        @PathVariable Long showtimeId,
        @Valid @ModelAttribute("seatSelectionForm") SeatSelectionForm form,
        BindingResult bindingResult,
        Model model,
        HttpSession httpSession,
        RedirectAttributes redirectAttributes
    ) {
        if (bindingResult.hasErrors()) {
            populateBookingModel(showtimeId, model);
            return "user/booking";
        }
        try {
            Showtime showtime = showtimeService.get(showtimeId);
            bookingService.validateSeatsAvailable(showtime, form.getSeatIds());
            BigDecimal total = bookingService.calculateTotal(showtime, form.getSeatIds());
            BookingSession session = new BookingSession();
            session.setShowtimeId(showtimeId);
            session.setSeatIds(form.getSeatIds());
            session.setTotalPrice(total);
            httpSession.setAttribute(BOOKING_SESSION_KEY, session);
            return "redirect:/payment";
        } catch (IllegalArgumentException ex) {
            bindingResult.rejectValue("seatIds", "seatIds.invalid", ex.getMessage());
            populateBookingModel(showtimeId, model);
            return "user/booking";
        }
    }

    @GetMapping({"/payment", "/booking/payment"})
    public String payment(HttpSession httpSession, Model model, RedirectAttributes redirectAttributes) {
        BookingSession session = (BookingSession) httpSession.getAttribute(BOOKING_SESSION_KEY);
        if (session == null || session.getSeatIds().isEmpty()) {
            redirectAttributes.addFlashAttribute("errorMessage", "Vui lòng chọn ghế trước khi thanh toán");
            return "redirect:/movies";
        }
        Showtime showtime = showtimeService.get(session.getShowtimeId());
        model.addAttribute("bookingSession", session);
        model.addAttribute("showtime", showtime);
        model.addAttribute("movie", showtime.getMovie());
        model.addAttribute("cinema", showtime.getTheater());
        if (!model.containsAttribute("paymentMethodForm")) {
            model.addAttribute("paymentMethodForm", new PaymentMethodForm());
        }
        return "user/payment";
    }

    @PostMapping({"/payment/confirm", "/booking/confirm"})
    public String confirmPayment(
        @Valid @ModelAttribute("paymentMethodForm") PaymentMethodForm form,
        BindingResult bindingResult,
        HttpSession httpSession,
        Authentication authentication,
        HttpServletRequest request,
        Model model,
        RedirectAttributes redirectAttributes
    ) {
        BookingSession session = (BookingSession) httpSession.getAttribute(BOOKING_SESSION_KEY);
        AppUser user = userService.getCurrentUser(authentication);
        if (session == null || user == null) {
            return "redirect:/movies";
        }
        if (bindingResult.hasErrors()) {
            populatePaymentModel(session, model);
            return "user/payment";
        }
        try {
            if ("VnPay".equals(form.getPaymentMethod())) {
                String txnRef = vnpayService.buildTxnRef();
                httpSession.setAttribute(VNPAY_TXN_REF_KEY, txnRef);
                vnpayPendingPaymentService.save(txnRef, user.getId(), session);
                return "redirect:" + vnpayService.createPaymentUrl(session, request, txnRef);
            }
            Booking booking = bookingService.createConfirmedBooking(user, session, form.getPaymentMethod());
            httpSession.removeAttribute(BOOKING_SESSION_KEY);
            return "redirect:/payment/success/" + booking.getBookingCode();
        } catch (IllegalArgumentException ex) {
            bindingResult.reject("payment.invalid", ex.getMessage());
            populatePaymentModel(session, model);
            return "user/payment";
        }
    }

    @GetMapping("/payment/vnpay-return")
    public String vnpayReturn(
        @org.springframework.web.bind.annotation.RequestParam Map<String, String> params,
        HttpSession httpSession,
        Model model,
        RedirectAttributes redirectAttributes
    ) {
        String txnRef = params.get("vnp_TxnRef");
        VnpayPendingPaymentService.PendingPayment pendingPayment = vnpayPendingPaymentService.consume(txnRef);

        if (pendingPayment == null) {
            model.addAttribute("errorMessage", "Phiên thanh toán đã hết hạn hoặc đã được xử lý. Vui lòng chọn ghế lại.");
            return "user/payment-failure";
        }
        BookingSession session = pendingPayment.session();
        AppUser user = userService.get(pendingPayment.userId());

        if (!vnpayService.isValidSignature(params) || !vnpayService.isExpectedAmount(params, session)) {
            model.addAttribute("errorMessage", "Thanh toán VNPAY không hợp lệ hoặc đã bị thay đổi dữ liệu.");
            return "user/payment-failure";
        }
        if (!vnpayService.isSuccessful(params)) {
            model.addAttribute("errorMessage", "Thanh toán VNPAY chưa thành công.");
            return "user/payment-failure";
        }

        try {
            String transactionId = params.get("vnp_TransactionNo");
            Booking booking = bookingService.createConfirmedBooking(user, session, "VnPay", transactionId);
            httpSession.removeAttribute(BOOKING_SESSION_KEY);
            httpSession.removeAttribute(VNPAY_TXN_REF_KEY);
            model.addAttribute("booking", booking);
            return "user/payment-success";
        } catch (IllegalArgumentException ex) {
            model.addAttribute("errorMessage", ex.getMessage());
            return "user/payment-failure";
        }
    }

    @GetMapping({"/payment/failure", "/booking/failure"})
    public String failure() {
        return "user/payment-failure";
    }

    @GetMapping({"/payment/success/{bookingCode}", "/booking/success/{bookingCode}"})
    public String success(@PathVariable String bookingCode, Model model, Principal principal) {
        Booking booking = bookingService.findByCode(bookingCode);
        if (!booking.getUser().getEmail().equalsIgnoreCase(principal.getName())) {
            return "redirect:/profile";
        }
        model.addAttribute("booking", booking);
        return "user/payment-success";
    }

    private void populateBookingModel(Long showtimeId, Model model) {
        Showtime showtime = showtimeService.get(showtimeId);
        List<SeatView> seats = showtimeService.buildSeatMap(showtime);
        Map<String, List<SeatView>> seatsByRow = seats.stream()
            .collect(Collectors.groupingBy(SeatView::row, java.util.LinkedHashMap::new, Collectors.toList()));
        model.addAttribute("showtime", showtime);
        model.addAttribute("movie", showtime.getMovie());
        model.addAttribute("cinema", showtime.getTheater());
        model.addAttribute("seatsByRow", seatsByRow);
    }

    private void populatePaymentModel(BookingSession session, Model model) {
        Showtime showtime = showtimeService.get(session.getShowtimeId());
        model.addAttribute("bookingSession", session);
        model.addAttribute("showtime", showtime);
        model.addAttribute("movie", showtime.getMovie());
        model.addAttribute("cinema", showtime.getTheater());
    }
}
