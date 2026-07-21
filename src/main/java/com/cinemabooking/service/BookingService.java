package com.cinemabooking.service;

import com.cinemabooking.model.*;
import com.cinemabooking.dto.BookingSession;
import com.cinemabooking.dto.SeatView;
import com.cinemabooking.repository.BookingRepository;
import com.cinemabooking.repository.PaymentRepository;
import com.cinemabooking.repository.ShowtimeRepository;
import jakarta.persistence.EntityNotFoundException;
import jakarta.transaction.Transactional;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.HashSet;
import java.util.List;
import java.util.Optional;
import java.util.Set;

import org.springframework.beans.factory.annotation.Value;

import java.text.NumberFormat;
import java.util.HashMap;
import java.util.Locale;
import java.util.Map;

@Service
public class BookingService {

    private static final Set<String> ALLOWED_PAYMENT_METHODS = Set.of("VietQR", "VnPay", "Viettel Money", "Payoo");
    private static final int MAX_SEATS_PER_BOOKING = 8;

    private final BookingRepository bookingRepository;
    private final PaymentRepository paymentRepository;
    private final ShowtimeRepository showtimeRepository;
    private final ShowtimeService showtimeService;
    private final MailService mailService;

    @Value("${app.base-url:http://localhost:8080}")
    private String baseUrl;

    public BookingService(
        BookingRepository bookingRepository,
        PaymentRepository paymentRepository,
        ShowtimeRepository showtimeRepository,
        ShowtimeService showtimeService,
        MailService mailService
    ) {
        this.bookingRepository = bookingRepository;
        this.paymentRepository = paymentRepository;
        this.showtimeRepository = showtimeRepository;
        this.showtimeService = showtimeService;
        this.mailService = mailService;
    }

    public BigDecimal calculateTotal(Showtime showtime, List<String> seatIds) {
        return seatIds.stream()
            .map(seatId -> showtimeService.priceForSeat(showtime, seatId))
            .reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    public List<Booking> findByUser(AppUser user) {
        return bookingRepository.findHistoryByUserId(user.getId());
    }

    public List<Booking> findRecent() {
        return bookingRepository.findRecentWithDetails().stream().limit(10).toList();
    }

    public List<Booking> findRecentBookings() {
        return findRecent();
    }

    public Booking findByCode(String code) {
        return bookingRepository.findByBookingCode(code)
            .orElseThrow(() -> new IllegalArgumentException("Không tìm thấy booking"));
    }

    public Booking getBookingDetailForUser(Long bookingId, AppUser user) {
        Booking booking = bookingRepository.findDetailedById(bookingId)
            .orElseThrow(() -> new IllegalArgumentException("Không tìm thấy booking"));
        if (!booking.getUser().getId().equals(user.getId())) {
            throw new org.springframework.security.access.AccessDeniedException("Bạn không có quyền xem booking này");
        }
        return booking;
    }

    public List<Booking> findAllDetailed() {
        return bookingRepository.findAllWithDetails();
    }

    public Page<Booking> searchAdmin(String query, BookingStatus bookingStatus, PaymentStatus paymentStatus, Pageable pageable) {
        return bookingRepository.searchAdmin(query, bookingStatus, paymentStatus, pageable);
    }

    public Booking getBookingDetailForAdmin(Long bookingId) {
        return bookingRepository.findDetailedById(bookingId)
            .orElseThrow(() -> new EntityNotFoundException("Không tìm thấy booking"));
    }

    @Transactional
    public Booking createConfirmedBooking(AppUser user, BookingSession session, String paymentMethod) {
        return createConfirmedBooking(user, session, paymentMethod, "TXN" + System.currentTimeMillis());
    }

    @Transactional
    public Booking createConfirmedBooking(AppUser user, BookingSession session, String paymentMethod, String transactionId) {
        if (paymentMethod == null || !ALLOWED_PAYMENT_METHODS.contains(paymentMethod)) {
            throw new IllegalArgumentException("Phương thức thanh toán không hợp lệ");
        }
        Showtime showtime = showtimeRepository.findForBooking(session.getShowtimeId())
            .orElseThrow(() -> new IllegalArgumentException("Không tìm thấy suất chiếu"));

        validateSeatsAvailable(showtime, session.getSeatIds());

        BigDecimal total = calculateTotal(showtime, session.getSeatIds());
        Booking booking = new Booking();
        booking.setUser(user);
        booking.setShowtime(showtime);
        booking.setSeatIds(new java.util.ArrayList<>(session.getSeatIds()));
        booking.setTotalPrice(total);
        booking.setPaymentMethod(paymentMethod);
        booking.setBookingStatus(BookingStatus.PAID);
        booking.setPaymentStatus(PaymentStatus.SUCCESS);
        booking.setBookingDate(LocalDateTime.now());
        booking.setBookingCode(generateBookingCode());
        booking.setExpiryTime(LocalDateTime.now().plusMinutes(5));
        booking.setUsed(false);
        bookingRepository.save(booking);

        showtime.setAvailableSeats(Math.max(0, showtime.getAvailableSeats() - session.getSeatIds().size()));
        showtimeRepository.save(showtime);

        Payment payment = new Payment();
        payment.setBooking(booking);
        payment.setAmount(total);
        payment.setPaymentMethod(paymentMethod);
        payment.setPaymentStatus(PaymentStatus.SUCCESS);
        payment.setPaymentDate(LocalDateTime.now());
        payment.setTransactionId(transactionId == null || transactionId.isBlank() ? "TXN" + System.currentTimeMillis() : transactionId);
        paymentRepository.save(payment);

        showtimeService.updateShowtimeStatusIfNeeded(showtime.getId());
        sendBookingConfirmationEmail(booking);
        return booking;
    }

    public void validateSeatsAvailable(Showtime showtime, List<String> requestedSeats) {
        if (showtime.getStatus() == ShowtimeStatus.CANCELLED) {
            throw new IllegalArgumentException("Suất chiếu đã bị hủy");
        }
        if (showtimeService.isShowtimeExpired(showtime)) {
            throw new IllegalArgumentException("Suất chiếu đã quá giờ đặt vé");
        }
        if (showtimeService.isShowtimeSoldOut(showtime)) {
            throw new IllegalArgumentException("Suất chiếu đã hết vé");
        }
        if (requestedSeats == null || requestedSeats.isEmpty()) {
            throw new IllegalArgumentException("Vui lòng chọn ít nhất 1 ghế");
        }
        if (requestedSeats.size() > MAX_SEATS_PER_BOOKING) {
            throw new IllegalArgumentException("Mỗi lần đặt tối đa 8 ghế");
        }
        Set<String> requested = new HashSet<>(requestedSeats);
        if (requested.size() != requestedSeats.size()) {
            throw new IllegalArgumentException("Danh sách ghế không hợp lệ");
        }
        Set<String> validSeatIds = showtimeService.buildSeatMap(showtime).stream()
            .map(SeatView::id)
            .collect(java.util.stream.Collectors.toSet());
        if (!validSeatIds.containsAll(requested)) {
            throw new IllegalArgumentException("Danh sách ghế không hợp lệ");
        }
        Set<String> booked = new HashSet<>();
        for (Booking booking : bookingRepository.findByShowtimeIdAndBookingStatus(showtime.getId(), BookingStatus.PAID)) {
            booked.addAll(booking.getSeatIds());
        }
        requested.retainAll(booked);
        if (!requested.isEmpty()) {
            throw new IllegalArgumentException("Một số ghế đã được đặt: " + String.join(", ", requested));
        }
        if (showtime.getAvailableSeats() < requestedSeats.size()) {
            throw new IllegalArgumentException("Không đủ ghế trống");
        }
    }

    public BigDecimal totalCompletedRevenue() {
        return bookingRepository.totalCompletedRevenue(PaymentStatus.SUCCESS);
    }

    public BigDecimal calculateTotalRevenue() {
        return totalCompletedRevenue();
    }

    public long countBookings() {
        return bookingRepository.count();
    }

    public long countAll() {
        return countBookings();
    }

    public long countCustomers() {
        return bookingRepository.countDistinctCustomers();
    }

    @Transactional
    public void cancelBooking(Long bookingId, AppUser user) {
        Booking booking = bookingRepository.findDetailedById(bookingId)
            .orElseThrow(() -> new IllegalArgumentException("Không tìm thấy booking"));
        if (!booking.getUser().getId().equals(user.getId())) {
            throw new org.springframework.security.access.AccessDeniedException("Bạn không có quyền hủy vé này");
        }
        if (booking.getBookingStatus() == BookingStatus.CANCELLED) {
            throw new IllegalArgumentException("Vé này đã bị hủy");
        }
        LocalDateTime showtimeStart = booking.getShowtime().getStartDateTime();
        if (showtimeStart.minusHours(24).isBefore(LocalDateTime.now())) {
            throw new IllegalArgumentException("Chỉ có thể hủy vé trước giờ chiếu ít nhất 24 giờ");
        }

        booking.setBookingStatus(BookingStatus.CANCELLED);
        booking.setPaymentStatus(PaymentStatus.REFUNDED);
        booking.setCancelledAt(LocalDateTime.now());
        booking.setRefundAmount(booking.getTotalPrice());

        Optional<Payment> payment = paymentRepository.findByBookingId(bookingId);
        payment.ifPresent(value -> {
            value.setPaymentStatus(PaymentStatus.REFUNDED);
            value.setPaymentDate(LocalDateTime.now());
            paymentRepository.save(value);
        });

        Showtime showtime = showtimeRepository.findForBooking(booking.getShowtime().getId())
            .orElseThrow(() -> new IllegalArgumentException("Không tìm thấy suất chiếu"));
        showtime.setAvailableSeats(showtime.getAvailableSeats() + booking.getSeatIds().size());
        showtimeRepository.save(showtime);
        bookingRepository.save(booking);
        showtimeService.updateShowtimeStatusIfNeeded(showtime.getId());
    }

    private String generateBookingCode() {
        String date = DateTimeFormatter.ofPattern("yyyyMMdd")
            .withZone(ZoneId.systemDefault())
            .format(Instant.now());
        return "BK" + date + System.currentTimeMillis() % 1000000;
    }

    private void sendBookingConfirmationEmail(Booking booking) {
        if (booking == null || booking.getUser() == null || booking.getUser().getEmail() == null) {
            return;
        }
        try {
            Map<String, Object> variables = new HashMap<>();
            AppUser user = booking.getUser();
            Showtime showtime = booking.getShowtime();
            variables.put("name", user.getFullName() == null || user.getFullName().isBlank() ? user.getEmail() : user.getFullName());
            variables.put("bookingCode", booking.getBookingCode());
            variables.put("movieTitle", showtime != null && showtime.getMovie() != null ? showtime.getMovie().getTitle() : "");
            variables.put("theaterName", showtime != null && showtime.getTheater() != null ? showtime.getTheater().getName() : "");
            variables.put("screenName", showtime != null && showtime.getScreen() != null ? showtime.getScreen().getName() : "");
            variables.put("showDate", showtime != null && showtime.getDate() != null ? showtime.getDate().format(DateTimeFormatter.ofPattern("dd/MM/yyyy")) : "");
            variables.put("showTime", showtime != null && showtime.getTime() != null ? showtime.getTime().format(DateTimeFormatter.ofPattern("HH:mm")) : "");
            variables.put("seats", booking.getSeatIds() == null ? "" : String.join(", ", booking.getSeatIds()));
            variables.put("totalPrice", formatCurrency(booking.getTotalPrice()));
            variables.put("paymentMethod", booking.getPaymentMethod() == null ? "" : booking.getPaymentMethod());
            variables.put("invoiceUrl", baseUrl + "/my-bookings");
            mailService.sendTemplate(user.getEmail(), "Xác nhận vé và hóa đơn", "email/booking-confirmation", variables);
        } catch (RuntimeException ex) {
            // Do not block booking flow if email fails.
        }
    }

    private String formatCurrency(BigDecimal value) {
        if (value == null) {
            return "0";
        }
        NumberFormat formatter = NumberFormat.getCurrencyInstance(new Locale("vi", "VN"));
        return formatter.format(value);
    }
}
