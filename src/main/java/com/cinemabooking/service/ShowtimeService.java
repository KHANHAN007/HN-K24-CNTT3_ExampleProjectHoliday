package com.cinemabooking.service;

import com.cinemabooking.model.*;
import com.cinemabooking.dto.SeatView;
import com.cinemabooking.dto.ShowtimeForm;
import com.cinemabooking.exception.BusinessException;
import com.cinemabooking.exception.FormValidationException;
import com.cinemabooking.repository.*;
import jakarta.persistence.EntityNotFoundException;
import jakarta.transaction.Transactional;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.*;

@Service
public class ShowtimeService {

    private static final List<String> ROWS = List.of("A", "B", "C", "D", "E", "F", "G", "H", "I", "J", "K", "L", "M", "N", "O");

    private final ShowtimeRepository showtimeRepository;
    private final BookingRepository bookingRepository;
    private final MovieRepository movieRepository;
    private final TheaterRepository theaterRepository;
    private final ScreenRepository screenRepository;

    public ShowtimeService(
        ShowtimeRepository showtimeRepository,
        BookingRepository bookingRepository,
        MovieRepository movieRepository,
        TheaterRepository theaterRepository,
        ScreenRepository screenRepository
    ) {
        this.showtimeRepository = showtimeRepository;
        this.bookingRepository = bookingRepository;
        this.movieRepository = movieRepository;
        this.theaterRepository = theaterRepository;
        this.screenRepository = screenRepository;
    }

    public List<Showtime> findAll() {
        return showtimeRepository.findAll();
    }

    public Page<Showtime> searchAdmin(String query, Long movieId, Long theaterId, ShowtimeStatus status, LocalDate date, Pageable pageable) {
        return showtimeRepository.searchAdmin(query, movieId, theaterId, status, date, pageable);
    }

    public Showtime get(Long id) {
        return showtimeRepository.findDetailedById(id)
            .orElseThrow(() -> new EntityNotFoundException("Không tìm thấy suất chiếu"));
    }

    public List<Showtime> findByMovie(Long movieId) {
        updateExpiredAndSoldOutShowtimes();
        return showtimeRepository.findByMovieIdAndStatusOrderByDateAscTimeAsc(movieId, ShowtimeStatus.UPCOMING).stream()
            .filter(showtime -> !isShowtimeExpired(showtime) && showtime.getStatus() != ShowtimeStatus.CANCELLED)
            .toList();
    }

    public List<Showtime> findByMovieAndDate(Long movieId, LocalDate date) {
        updateExpiredAndSoldOutShowtimes();
        return showtimeRepository.findByMovieIdAndDateAndStatusOrderByTimeAsc(movieId, date, ShowtimeStatus.UPCOMING).stream()
            .filter(showtime -> !isShowtimeExpired(showtime) && showtime.getStatus() != ShowtimeStatus.CANCELLED)
            .toList();
    }

    public List<SeatView> buildSeatMap(Showtime showtime) {
        Set<String> bookedSeatIds = new HashSet<>();
        for (Booking booking : bookingRepository.findByShowtimeIdAndBookingStatus(showtime.getId(), BookingStatus.PAID)) {
            bookedSeatIds.addAll(booking.getSeatIds());
        }

        Screen screen = showtime.getScreen();
        int rows = Math.min(screen.getRows(), ROWS.size());
        int seatsPerRow = screen.getSeatsPerRow();
        List<SeatView> seats = new ArrayList<>();
        for (int i = 0; i < rows; i++) {
            String row = ROWS.get(i);
            for (int number = 1; number <= seatsPerRow; number++) {
                String id = row + number;
                String type = number >= seatsPerRow - 2 ? "vip" : "standard";
                BigDecimal price = priceForType(showtime.getPrice(), type);
                String status = bookedSeatIds.contains(id) ? "booked" : "available";
                seats.add(new SeatView(id, row, number, type, status, price));
            }
        }
        return seats;
    }

    public BigDecimal priceForSeat(Showtime showtime, String seatId) {
        int number = extractSeatNumber(seatId);
        String type = number >= showtime.getScreen().getSeatsPerRow() - 2 ? "vip" : "standard";
        return priceForType(showtime.getPrice(), type);
    }

    @Transactional
    public Showtime save(ShowtimeForm form) {
        Showtime showtime = form.getId() == null
            ? new Showtime()
            : showtimeRepository.findById(form.getId()).orElseThrow(() -> new EntityNotFoundException("Không tìm thấy suất chiếu"));
        Long previousScreenId = showtime.getScreen() == null ? null : showtime.getScreen().getId();

        Screen screen = screenRepository.findById(form.getScreenId())
            .orElseThrow(() -> new EntityNotFoundException("Không tìm thấy phòng chiếu"));
        Theater theater = theaterRepository.findById(form.getTheaterId())
            .orElseThrow(() -> new EntityNotFoundException("Không tìm thấy rạp"));
        if (!"active".equalsIgnoreCase(theater.getStatus())) {
            throw new FormValidationException("theaterId", "Rạp đã ngừng hoạt động nên không thể tạo suất chiếu");
        }
        if (!"active".equalsIgnoreCase(screen.getStatus())) {
            throw new FormValidationException("screenId", "Phòng chiếu đã ngừng hoạt động nên không thể tạo suất chiếu");
        }
        if (screen.getTheater() == null) {
            screen.setTheater(theater);
            screenRepository.save(screen);
        } else if (!screen.getTheater().getId().equals(theater.getId())) {
            throw new FormValidationException("screenId", "Phòng chiếu không thuộc rạp đã chọn");
        }

        Movie movie = movieRepository.findById(form.getMovieId())
            .orElseThrow(() -> new EntityNotFoundException("Không tìm thấy phim"));
        if ("ended".equalsIgnoreCase(movie.getStatus())) {
            throw new FormValidationException("movieId", "Phim đã ngừng chiếu nên không thể tạo suất chiếu");
        }

        LocalDateTime startTime = resolveStartTime(form);
        if (startTime == null || !startTime.isAfter(LocalDateTime.now())) {
            throw new FormValidationException("date", "Thời gian bắt đầu phải ở tương lai");
        }
        if (movie.getDuration() == null || movie.getDuration() < 1) {
            throw new FormValidationException("movieId", "Phim chưa có thời lượng hợp lệ");
        }
        int cleaningTimeMinutes = form.getCleaningTimeMinutes() == null ? 0 : form.getCleaningTimeMinutes();
        LocalDateTime endTime = startTime.plusMinutes(movie.getDuration());
        LocalDateTime realEndTime = endTime.plusMinutes(cleaningTimeMinutes);
        if (showtimeRepository.countConflicts(screen.getId(), showtime.getId(), startTime, realEndTime) > 0) {
            throw new FormValidationException("time", "Phòng đã có suất chiếu trùng thời gian");
        }
        boolean screenChanged = previousScreenId != null && !previousScreenId.equals(screen.getId());
        boolean hasBookings = showtime.getId() != null && bookingRepository.existsByShowtimeId(showtime.getId());
        if (screenChanged && hasBookings) {
            throw new FormValidationException("screenId", "Không thể đổi phòng của suất chiếu đã có vé đặt");
        }

        showtime.setMovie(movie);
        showtime.setTheater(theater);
        showtime.setScreen(screen);
        showtime.setDate(form.getDate());
        showtime.setTime(form.getTime());
        showtime.setCleaningTimeMinutes(cleaningTimeMinutes);
        showtime.setFormat(form.getFormat());
        showtime.setLanguage(form.getLanguage());
        showtime.setPrice(form.getPrice());
        showtime.setTotalSeats(form.getTotalSeats() == null ? screen.getTotalSeats() : form.getTotalSeats());
        showtime.setAvailableSeats(form.getAvailableSeats() == null ? showtime.getTotalSeats() : form.getAvailableSeats());
        showtime.setStatus(parseStatus(form.getStatus(), showtime));
        Showtime saved = showtimeRepository.save(showtime);
        syncMovieStatus(movie.getId());
        return saved;
    }

    @Transactional
    public void delete(Long id) {
        Showtime showtime = showtimeRepository.findDetailedById(id)
            .orElseThrow(() -> new EntityNotFoundException("Không tìm thấy suất chiếu"));
        if (!showtime.getStartDateTime().isAfter(LocalDateTime.now())) {
            throw new BusinessException("Không thể xóa suất chiếu đã bắt đầu hoặc đã kết thúc.");
        }
        if (bookingRepository.existsByShowtimeIdAndBookingStatusIn(id, EnumSet.of(BookingStatus.PAID, BookingStatus.PENDING))) {
            throw new BusinessException("Không thể xóa suất chiếu này vì đã có vé/booking đang hoạt động. Hãy hủy suất chiếu nếu cần.");
        }
        if (bookingRepository.existsByShowtimeId(id)) {
            throw new BusinessException("Không thể xóa suất chiếu này vì đã có lịch sử đặt vé.");
        }
        Long movieId = showtime.getMovie().getId();
        showtimeRepository.delete(showtime);
        syncMovieStatus(movieId);
    }

    public ShowtimeForm toForm(Showtime showtime) {
        ShowtimeForm form = new ShowtimeForm();
        form.setId(showtime.getId());
        form.setMovieId(showtime.getMovie().getId());
        form.setTheaterId(showtime.getTheater().getId());
        form.setScreenId(showtime.getScreen().getId());
        form.setDate(showtime.getDate());
        form.setTime(showtime.getTime());
        form.setCleaningTimeMinutes(showtime.getCleaningTimeMinutes());
        form.setFormat(showtime.getFormat());
        form.setLanguage(showtime.getLanguage());
        form.setPrice(showtime.getPrice());
        form.setTotalSeats(showtime.getTotalSeats());
        form.setAvailableSeats(showtime.getAvailableSeats());
        form.setStatus(showtime.getStatus().name());
        return form;
    }

    public boolean isShowtimeExpired(Showtime showtime) {
        return showtime.getStartDateTime().isBefore(LocalDateTime.now());
    }

    public boolean isShowtimeSoldOut(Showtime showtime) {
        return showtime.getAvailableSeats() != null && showtime.getAvailableSeats() <= 0;
    }

    public int getAvailableSeats(Long showtimeId) {
        return get(showtimeId).getAvailableSeats();
    }

    @Transactional
    public void updateShowtimeStatusIfNeeded(Long showtimeId) {
        Showtime showtime = showtimeRepository.findById(showtimeId)
            .orElseThrow(() -> new EntityNotFoundException("Không tìm thấy suất chiếu"));
        ShowtimeStatus nextStatus = resolveStatus(showtime);
        if (showtime.getStatus() != nextStatus) {
            showtime.setStatus(nextStatus);
            showtimeRepository.save(showtime);
        }
    }

    @Transactional
    @Scheduled(fixedRate = 60000)
    public void updateExpiredAndSoldOutShowtimes() {
        for (Showtime showtime : showtimeRepository.findByStatusIn(List.of(ShowtimeStatus.UPCOMING, ShowtimeStatus.NOW_SHOWING, ShowtimeStatus.SOLD_OUT))) {
            ShowtimeStatus nextStatus = resolveStatus(showtime);
            if (showtime.getStatus() != nextStatus) {
                showtime.setStatus(nextStatus);
                showtimeRepository.save(showtime);
            }
        }
    }

    private BigDecimal priceForType(BigDecimal basePrice, String type) {
        if ("vip".equals(type)) {
            return basePrice.multiply(BigDecimal.valueOf(1.5)).setScale(0, RoundingMode.HALF_UP);
        }
        return basePrice;
    }

    private int extractSeatNumber(String seatId) {
        String digits = seatId.replaceAll("\\D", "");
        return digits.isBlank() ? 0 : Integer.parseInt(digits);
    }

    private void validateShowtimeTiming(Showtime showtime) {
        if (showtime.getStartDateTime().isBefore(LocalDateTime.now())) {
            throw new IllegalArgumentException("Suất chiếu phải ở tương lai");
        }
    }

    private void validateScreenBelongsToTheater(Long screenId, Long theaterId) {
        Screen screen = screenRepository.findById(screenId)
            .orElseThrow(() -> new EntityNotFoundException("Không tìm thấy phòng chiếu"));
        if (!screen.getTheater().getId().equals(theaterId)) {
            throw new IllegalArgumentException("Phòng chiếu không thuộc rạp đã chọn");
        }
    }

    private void validateNoConflict(Showtime showtime) {
        boolean conflict = showtimeRepository.countConflicts(
            showtime.getScreen().getId(),
            showtime.getId(),
            showtime.getStartDateTime(),
            showtime.getRealEndDateTime()
        ) > 0;
        if (conflict) {
            throw new IllegalArgumentException("Suất chiếu bị trùng thời gian trong cùng phòng");
        }
    }

    private ShowtimeStatus deriveInitialStatus(Showtime showtime, String requestedStatus) {
        if (requestedStatus != null && "CANCELLED".equalsIgnoreCase(requestedStatus)) {
            return ShowtimeStatus.CANCELLED;
        }
        return resolveStatus(showtime);
    }

    private ShowtimeStatus resolveStatus(Showtime showtime) {
        if (showtime.getStatus() == ShowtimeStatus.CANCELLED) {
            return ShowtimeStatus.CANCELLED;
        }
        if (isShowtimeExpired(showtime)) {
            return ShowtimeStatus.ENDED;
        }
        if (isShowtimeSoldOut(showtime)) {
            return ShowtimeStatus.SOLD_OUT;
        }
        if (!showtime.getStartDateTime().isAfter(LocalDateTime.now())) {
            return ShowtimeStatus.NOW_SHOWING;
        }
        return ShowtimeStatus.UPCOMING;
    }

    private void syncMovieStatus(Long movieId) {
        if (movieId == null) {
            return;
        }
        Movie movie = movieRepository.findById(movieId)
            .orElseThrow(() -> new EntityNotFoundException("Không tìm thấy phim"));
        String nextStatus = showtimeRepository.countFutureBookableByMovieId(movieId, LocalDateTime.now()) > 0
            ? "now-showing"
            : "coming-soon";
        if (!nextStatus.equals(movie.getStatus())) {
            movie.setStatus(nextStatus);
            movieRepository.save(movie);
        }
    }

    private LocalDateTime resolveStartTime(ShowtimeForm form) {
        if (form.getDate() == null || form.getTime() == null) {
            return null;
        }
        return LocalDateTime.of(form.getDate(), form.getTime());
    }

    private ShowtimeStatus parseStatus(String requestedStatus, Showtime showtime) {
        if (requestedStatus == null || requestedStatus.isBlank()) {
            return resolveStatus(showtime);
        }
        try {
            return ShowtimeStatus.valueOf(requestedStatus.trim().toUpperCase(Locale.ROOT));
        } catch (IllegalArgumentException ex) {
            return resolveStatus(showtime);
        }
    }
}
