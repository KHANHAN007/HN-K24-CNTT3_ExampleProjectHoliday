package com.cinemabooking.controller.api;

import com.cinemabooking.model.AppUser;
import com.cinemabooking.model.Banner;
import com.cinemabooking.model.Booking;
import com.cinemabooking.model.BookingStatus;
import com.cinemabooking.model.Genre;
import com.cinemabooking.model.Movie;
import com.cinemabooking.model.News;
import com.cinemabooking.model.Payment;
import com.cinemabooking.model.PaymentStatus;
import com.cinemabooking.model.Promotion;
import com.cinemabooking.model.Screen;
import com.cinemabooking.model.Showtime;
import com.cinemabooking.model.ShowtimeStatus;
import com.cinemabooking.model.Theater;
import com.cinemabooking.dto.BookingSession;
import com.cinemabooking.dto.MovieForm;
import com.cinemabooking.dto.SeatView;
import com.cinemabooking.dto.ShowtimeForm;
import com.cinemabooking.dto.TheaterForm;
import com.cinemabooking.repository.BannerRepository;
import com.cinemabooking.repository.BookingRepository;
import com.cinemabooking.repository.GenreRepository;
import com.cinemabooking.repository.MovieRepository;
import com.cinemabooking.repository.NewsRepository;
import com.cinemabooking.repository.PaymentRepository;
import com.cinemabooking.repository.PromotionRepository;
import com.cinemabooking.repository.ScreenRepository;
import com.cinemabooking.repository.ShowtimeRepository;
import com.cinemabooking.repository.TheaterRepository;
import com.cinemabooking.repository.UserRepository;
import com.cinemabooking.service.BookingService;
import com.cinemabooking.service.FavoriteMovieService;
import com.cinemabooking.service.MovieService;
import com.cinemabooking.service.ScreenService;
import com.cinemabooking.service.ShowtimeService;
import com.cinemabooking.service.TheaterService;
import com.cinemabooking.service.VnpayService;
import jakarta.servlet.http.HttpServletRequest;
import java.math.BigDecimal;
import java.nio.charset.StandardCharsets;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.Base64;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

@RestController
@RequestMapping("/api")
public class CinemaRestApiController {

    private final MovieService movieService;
    private final TheaterService theaterService;
    private final ScreenService screenService;
    private final ShowtimeService showtimeService;
    private final BookingService bookingService;
    private final MovieRepository movieRepository;
    private final GenreRepository genreRepository;
    private final TheaterRepository theaterRepository;
    private final ScreenRepository screenRepository;
    private final ShowtimeRepository showtimeRepository;
    private final BookingRepository bookingRepository;
    private final PaymentRepository paymentRepository;
    private final UserRepository userRepository;
    private final NewsRepository newsRepository;
    private final PromotionRepository promotionRepository;
    private final BannerRepository bannerRepository;
    private final PasswordEncoder passwordEncoder;
    private final VnpayService vnpayService;
    private final FavoriteMovieService favoriteMovieService;

    public CinemaRestApiController(
        MovieService movieService,
        TheaterService theaterService,
        ScreenService screenService,
        ShowtimeService showtimeService,
        BookingService bookingService,
        MovieRepository movieRepository,
        GenreRepository genreRepository,
        TheaterRepository theaterRepository,
        ScreenRepository screenRepository,
        ShowtimeRepository showtimeRepository,
        BookingRepository bookingRepository,
        PaymentRepository paymentRepository,
        UserRepository userRepository,
        NewsRepository newsRepository,
        PromotionRepository promotionRepository,
        BannerRepository bannerRepository,
        PasswordEncoder passwordEncoder,
        VnpayService vnpayService,
        FavoriteMovieService favoriteMovieService
    ) {
        this.movieService = movieService;
        this.theaterService = theaterService;
        this.screenService = screenService;
        this.showtimeService = showtimeService;
        this.bookingService = bookingService;
        this.movieRepository = movieRepository;
        this.genreRepository = genreRepository;
        this.theaterRepository = theaterRepository;
        this.screenRepository = screenRepository;
        this.showtimeRepository = showtimeRepository;
        this.bookingRepository = bookingRepository;
        this.paymentRepository = paymentRepository;
        this.userRepository = userRepository;
        this.newsRepository = newsRepository;
        this.promotionRepository = promotionRepository;
        this.bannerRepository = bannerRepository;
        this.passwordEncoder = passwordEncoder;
        this.vnpayService = vnpayService;
        this.favoriteMovieService = favoriteMovieService;
    }

    @GetMapping("/genres")
    public List<Map<String, Object>> genres() {
        return genreRepository.findAll().stream().map(ApiMapper::genre).toList();
    }

    @GetMapping("/genres/{id}")
    public Map<String, Object> genre(@PathVariable Long id) {
        return ApiMapper.genre(genreRepository.findById(id).orElseThrow(() -> notFound("Không tìm thấy thể loại")));
    }

    @PostMapping("/genres")
    @ResponseStatus(HttpStatus.CREATED)
    public Map<String, Object> createGenre(@RequestBody Map<String, Object> payload) {
        return ApiMapper.genre(genreRepository.save(genreEntity(null, payload)));
    }

    @PatchMapping("/genres/{id}")
    public Map<String, Object> updateGenre(@PathVariable Long id, @RequestBody Map<String, Object> payload) {
        return ApiMapper.genre(genreRepository.save(genreEntity(id, payload)));
    }

    @DeleteMapping("/genres/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteGenre(@PathVariable Long id) {
        Genre genre = genreRepository.findById(id).orElseThrow(() -> notFound("Không tìm thấy thể loại"));
        genreRepository.delete(genre);
    }

    @GetMapping("/movies")
    public List<Map<String, Object>> movies(@RequestParam(required = false) String status, @RequestParam(required = false) Long genreId, @RequestParam(required = false, name = "search") String search) {
        return detailedMovies(movieService.search(blank(status), genreId, blank(search))).stream().map(ApiMapper::movie).toList();
    }

    @GetMapping("/movies/{id}")
    public Map<String, Object> movie(@PathVariable Long id) {
        return ApiMapper.movie(movieService.getMovie(id));
    }

    @GetMapping("/movies/search")
    public List<Map<String, Object>> movieSearch(@RequestParam(name = "q", required = false) String query) {
        return detailedMovies(movieService.search(null, null, blank(query))).stream().map(ApiMapper::movie).toList();
    }

    @GetMapping("/movies/theater/{theaterId}")
    public List<Map<String, Object>> moviesByTheater(@PathVariable Long theaterId) {
        List<Long> ids = showtimeRepository.findAll().stream()
            .filter(showtime -> showtime.getTheater() != null && theaterId.equals(showtime.getTheater().getId()))
            .map(showtime -> showtime.getMovie().getId())
            .distinct()
            .toList();
        return movieRepository.findAllByIdInWithDetails(ids).stream().map(ApiMapper::movie).toList();
    }

    @GetMapping("/theaters/{theaterId}/movies")
    public List<Map<String, Object>> theaterMovies(@PathVariable Long theaterId) {
        return moviesByTheater(theaterId);
    }

    @PostMapping("/movies")
    @ResponseStatus(HttpStatus.CREATED)
    public Map<String, Object> createMovie(@RequestBody Map<String, Object> payload) {
        return ApiMapper.movie(movieService.save(movieForm(null, payload)));
    }

    @PatchMapping("/movies/{id}")
    public Map<String, Object> updateMovie(@PathVariable Long id, @RequestBody Map<String, Object> payload) {
        return ApiMapper.movie(movieService.save(movieForm(id, payload)));
    }

    @DeleteMapping("/movies/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteMovie(@PathVariable Long id) {
        movieService.delete(id);
    }

    @GetMapping("/theaters")
    public List<Map<String, Object>> theaters(@RequestParam(required = false) String city) {
        List<Theater> theaters = blank(city) == null ? theaterRepository.findAll() : theaterRepository.findByCityAndStatusOrderByName(city, "active");
        return theaters.stream().map(ApiMapper::theater).toList();
    }

    @GetMapping("/theaters/{id}")
    public Map<String, Object> theater(@PathVariable Long id) {
        return ApiMapper.theater(theaterService.get(id));
    }

    @PostMapping("/theaters")
    @ResponseStatus(HttpStatus.CREATED)
    public Map<String, Object> createTheater(@RequestBody Map<String, Object> payload) {
        return ApiMapper.theater(theaterService.save(theaterForm(null, payload)));
    }

    @PatchMapping("/theaters/{id}")
    public Map<String, Object> updateTheater(@PathVariable Long id, @RequestBody Map<String, Object> payload) {
        return ApiMapper.theater(theaterService.save(theaterForm(id, payload)));
    }

    @DeleteMapping("/theaters/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteTheater(@PathVariable Long id) {
        theaterService.delete(id);
    }

    @GetMapping("/screens")
    public List<Map<String, Object>> screens(@RequestParam(required = false) Long theaterId) {
        List<Screen> screens = theaterId == null ? screenRepository.findAll() : screenRepository.findByTheaterIdOrderByName(theaterId);
        return screens.stream().map(ApiMapper::screen).toList();
    }

    @GetMapping("/screens/{id}")
    public Map<String, Object> screen(@PathVariable Long id) {
        return ApiMapper.screen(screenService.get(id));
    }

    @PostMapping("/screens")
    @ResponseStatus(HttpStatus.CREATED)
    public Map<String, Object> createScreen(@RequestBody Map<String, Object> payload) {
        return ApiMapper.screen(screenRepository.save(screenEntity(null, payload)));
    }

    @PatchMapping("/screens/{id}")
    public Map<String, Object> updateScreen(@PathVariable Long id, @RequestBody Map<String, Object> payload) {
        return ApiMapper.screen(screenRepository.save(screenEntity(id, payload)));
    }

    @DeleteMapping("/screens/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteScreen(@PathVariable Long id) {
        screenService.delete(id);
    }

    @GetMapping("/showtimes")
    public List<Map<String, Object>> showtimes(@RequestParam(required = false) Long movieId, @RequestParam(required = false) Long theaterId, @RequestParam(required = false) String date) {
        return showtimeRepository.findAll().stream()
            .filter(showtime -> movieId == null || movieId.equals(showtime.getMovie().getId()))
            .filter(showtime -> theaterId == null || theaterId.equals(showtime.getTheater().getId()))
            .filter(showtime -> blank(date) == null || LocalDate.parse(date).equals(showtime.getDate()))
            .map(ApiMapper::showtime)
            .toList();
    }

    @GetMapping("/showtimes/{id}")
    public Map<String, Object> showtime(@PathVariable Long id) {
        return ApiMapper.showtime(showtimeService.get(id));
    }

    @GetMapping("/showtimes/{id}/pricing")
    public Map<String, Object> showtimePricing(@PathVariable Long id) {
        Showtime showtime = showtimeService.get(id);
        BigDecimal standard = showtime.getPrice() == null ? BigDecimal.valueOf(80000) : showtime.getPrice();
        BigDecimal vip = standard.multiply(BigDecimal.valueOf(1.5));
        BigDecimal couple = standard.multiply(BigDecimal.valueOf(2));
        Map<String, Object> response = new LinkedHashMap<>();
        response.put("showtimeId", showtime.getId());
        response.put("basePrice", standard);
        response.put("screenType", showtime.getScreen() == null ? "Standard" : showtime.getScreen().getType());
        response.put("screenMultiplier", 1);
        response.put("timeSlot", "normal");
        response.put("timeMultiplier", 1);
        response.put("seatMultipliers", Map.of("standard", 1, "vip", 1.5, "couple", 2));
        response.put("prices", Map.of("standard", standard, "vip", vip, "couple", couple));
        response.put("standard", standard);
        response.put("vip", vip);
        response.put("couple", couple);
        response.put("currency", "VND");
        return response;
    }

    @GetMapping("/showtimes/{id}/booked-seats")
    public List<String> bookedSeats(@PathVariable Long id) {
        return showtimeService.buildSeatMap(showtimeService.get(id)).stream()
            .filter(seat -> "booked".equalsIgnoreCase(seat.status()))
            .map(SeatView::id)
            .toList();
    }

    @GetMapping("/showtimes/movie/{movieId}")
    public List<Map<String, Object>> showtimesByMovie(@PathVariable Long movieId, @RequestParam(required = false) String date) {
        List<Showtime> showtimes = blank(date) == null
            ? showtimeService.findByMovie(movieId)
            : showtimeService.findByMovieAndDate(movieId, LocalDate.parse(date));
        return showtimes.stream().map(ApiMapper::showtime).toList();
    }

    @PostMapping("/showtimes")
    @ResponseStatus(HttpStatus.CREATED)
    public Map<String, Object> createShowtime(@RequestBody Map<String, Object> payload) {
        return ApiMapper.showtime(showtimeService.save(showtimeForm(null, payload)));
    }

    @PatchMapping("/showtimes/{id}")
    public Map<String, Object> updateShowtime(@PathVariable Long id, @RequestBody Map<String, Object> payload) {
        return ApiMapper.showtime(showtimeService.save(showtimeForm(id, payload)));
    }

    @DeleteMapping("/showtimes/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteShowtime(@PathVariable Long id) {
        showtimeService.delete(id);
    }

    @GetMapping("/seats/showtime/{showtimeId}")
    public Map<String, Object> seatsByShowtime(@PathVariable Long showtimeId) {
        Showtime showtime = showtimeService.get(showtimeId);
        List<Map<String, Object>> seats = showtimeService.buildSeatMap(showtime).stream().map(ApiMapper::seat).toList();
        return Map.of(
            "showtimeId", showtime.getId(),
            "screenId", showtime.getScreen().getId(),
            "screenName", showtime.getScreen().getName(),
            "totalSeats", showtime.getTotalSeats(),
            "availableSeats", showtime.getAvailableSeats(),
            "seats", seats
        );
    }

    @GetMapping("/seats")
    public List<Map<String, Object>> seats(@RequestParam Long showtimeId, @RequestParam(required = false) String status) {
        return showtimeService.buildSeatMap(showtimeService.get(showtimeId)).stream()
            .filter(seat -> blank(status) == null || status.equalsIgnoreCase(seat.status()))
            .map(ApiMapper::seat)
            .toList();
    }

    @GetMapping("/seats/status")
    public Map<String, Object> seatStatus(@RequestParam Long showtimeId) {
        return Map.of(
            "showtimeId", showtimeId,
            "lockedSeats", List.of(),
            "bookedSeats", bookedSeats(showtimeId),
            "timestamp", LocalDateTime.now().toString()
        );
    }

    @PostMapping("/seats/lock")
    public Map<String, Object> lockSeats(@RequestBody Map<String, Object> payload) {
        Long showtimeId = longValue(payload.get("showtimeId"));
        List<String> seatIds = stringList(payload.get("seatIds"));
        Showtime showtime = showtimeService.get(showtimeId);
        try {
            bookingService.validateSeatsAvailable(showtime, seatIds);
            return Map.of(
                "success", true,
                "lockedSeats", seatIds,
                "expiresAt", LocalDateTime.now().plusMinutes(5).toString(),
                "expiresIn", 300
            );
        } catch (RuntimeException ex) {
            return Map.of("success", false, "error", ex.getMessage());
        }
    }

    @PostMapping("/seats/unlock")
    public Map<String, Object> unlockSeats(@RequestBody Map<String, Object> payload) {
        return Map.of(
            "success", true,
            "unlockedSeats", stringList(payload.get("seatIds")),
            "message", "Đã bỏ giữ ghế"
        );
    }

    @GetMapping("/bookings")
    public List<Map<String, Object>> bookings(@RequestParam(required = false) Long userId, Authentication authentication) {
        AppUser currentUser = currentUser(authentication);
        boolean admin = isAdmin(authentication);
        if (!admin && userId != null && !userId.equals(currentUser.getId())) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Bạn không có quyền xem booking này");
        }
        List<Booking> bookings = admin && userId == null
            ? bookingRepository.findAllWithDetails()
            : bookingRepository.findHistoryByUserId(userId == null ? currentUser.getId() : userId);
        return bookings.stream().map(ApiMapper::booking).toList();
    }

    @GetMapping("/bookings/{id}")
    public Map<String, Object> booking(@PathVariable Long id, Authentication authentication) {
        Booking booking = bookingRepository.findDetailedById(id).orElseThrow(() -> notFound("Không tìm thấy booking"));
        AppUser currentUser = currentUser(authentication);
        if (!isAdmin(authentication) && !booking.getUser().getId().equals(currentUser.getId())) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Bạn không có quyền xem booking này");
        }
        return ApiMapper.booking(booking);
    }

    @PostMapping("/bookings/validate")
    public Map<String, Object> validateBooking(@RequestBody Map<String, Object> payload) {
        Showtime showtime = showtimeService.get(longValue(payload.get("showtimeId")));
        List<String> seatIds = stringList(payload.get("seatIds"));
        try {
            bookingService.validateSeatsAvailable(showtime, seatIds);
            return Map.of("valid", true, "message", "Có thể đặt vé", "availableSeats", showtime.getAvailableSeats());
        } catch (RuntimeException ex) {
            return Map.of("valid", false, "message", ex.getMessage(), "availableSeats", showtime.getAvailableSeats(), "unavailableSeats", List.of());
        }
    }

    @PostMapping("/bookings")
    @ResponseStatus(HttpStatus.CREATED)
    public Map<String, Object> createBooking(@RequestBody Map<String, Object> payload, Authentication authentication) {
        BookingSession session = new BookingSession();
        Showtime showtime = showtimeService.get(longValue(payload.get("showtimeId")));
        List<String> seatIds = stringList(payload.get("seatIds"));
        session.setShowtimeId(showtime.getId());
        session.setSeatIds(seatIds);
        session.setTotalPrice(bookingService.calculateTotal(showtime, seatIds));
        String paymentMethod = string(payload.get("paymentMethod"), "VietQR");
        return ApiMapper.booking(bookingService.createConfirmedBooking(currentUser(authentication), session, paymentMethod));
    }

    @PatchMapping("/bookings/{id}")
    @Transactional
    public Map<String, Object> patchBooking(@PathVariable Long id, @RequestBody Map<String, Object> payload, Authentication authentication) {
        Booking booking = bookingRepository.findDetailedById(id).orElseThrow(() -> notFound("Không tìm thấy booking"));
        if (payload.containsKey("bookingStatus") && "cancelled".equalsIgnoreCase(String.valueOf(payload.get("bookingStatus")))) {
            bookingService.cancelBooking(id, currentUser(authentication));
            return ApiMapper.booking(bookingRepository.findDetailedById(id).orElseThrow());
        }
        if (payload.containsKey("isUsed")) {
            if (!isAdmin(authentication)) {
                throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Bạn không có quyền thực hiện thao tác này");
            }
            booking.setUsed(Boolean.TRUE.equals(payload.get("isUsed")));
        }
        return ApiMapper.booking(bookingRepository.save(booking));
    }

    @PostMapping("/bookings/{id}/cancel")
    public Map<String, Object> cancelBooking(@PathVariable Long id, Authentication authentication) {
        bookingService.cancelBooking(id, currentUser(authentication));
        return ApiMapper.booking(bookingRepository.findDetailedById(id).orElseThrow(() -> notFound("Không tìm thấy booking")));
    }

    @GetMapping("/bookings/statistics")
    public Map<String, Object> bookingStatistics(Authentication authentication) {
        AppUser user = currentUser(authentication);
        List<Booking> bookings = isAdmin(authentication) ? bookingRepository.findAllWithDetails() : bookingRepository.findHistoryByUserId(user.getId());
        BigDecimal revenue = bookings.stream()
            .filter(booking -> booking.getPaymentStatus() == PaymentStatus.SUCCESS)
            .map(Booking::getTotalPrice)
            .reduce(BigDecimal.ZERO, BigDecimal::add);
        return Map.of(
            "totalBookings", bookings.size(),
            "totalRevenue", revenue,
            "cancelledBookings", bookings.stream().filter(booking -> booking.getBookingStatus() == BookingStatus.CANCELLED).count()
        );
    }

    @GetMapping("/users/profile")
    public Map<String, Object> profile(Authentication authentication) {
        return ApiMapper.user(currentUser(authentication));
    }

    @GetMapping("/users")
    public List<Map<String, Object>> users() {
        return userRepository.findAll().stream().map(ApiMapper::user).toList();
    }

    @GetMapping("/users/{id}")
    public Map<String, Object> user(@PathVariable Long id) {
        return ApiMapper.user(userRepository.findById(id).orElseThrow(() -> notFound("Không tìm thấy người dùng")));
    }

    @PatchMapping("/users/{id}")
    public Map<String, Object> updateUser(@PathVariable Long id, @RequestBody Map<String, Object> payload, Authentication authentication) {
        AppUser user = userRepository.findById(id).orElseThrow(() -> notFound("Không tìm thấy người dùng"));
        if (!isAdmin(authentication) && !user.getEmail().equalsIgnoreCase(authentication.getName())) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Bạn không có quyền cập nhật người dùng này");
        }
        if (payload.containsKey("fullName")) {
            user.setFullName(string(payload.get("fullName"), user.getFullName()));
        }
        if (payload.containsKey("phone")) {
            user.setPhone(string(payload.get("phone"), user.getPhone()));
        }
        if (payload.containsKey("gender")) {
            user.setGender(string(payload.get("gender"), user.getGender()));
        }
        if (payload.containsKey("dateOfBirth") && blank(String.valueOf(payload.get("dateOfBirth"))) != null) {
            user.setDateOfBirth(LocalDate.parse(String.valueOf(payload.get("dateOfBirth"))));
        }
        if (isAdmin(authentication)) {
            if (payload.containsKey("role")) {
                user.setRole(normalizeRole(String.valueOf(payload.get("role"))));
            }
            if (payload.containsKey("status")) {
                user.setStatus(normalizeUserStatus(String.valueOf(payload.get("status"))));
            }
        }
        return ApiMapper.user(userRepository.save(user));
    }

    @PatchMapping("/users/{id}/password")
    public Map<String, String> updatePassword(@PathVariable Long id, @RequestBody Map<String, Object> payload, Authentication authentication) {
        AppUser user = userRepository.findById(id).orElseThrow(() -> notFound("Không tìm thấy người dùng"));
        if (!user.getEmail().equalsIgnoreCase(authentication.getName())) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Bạn không có quyền cập nhật mật khẩu này");
        }
        String currentPassword = String.valueOf(payload.get("currentPassword"));
        String newPassword = String.valueOf(payload.get("newPassword"));
        if (!passwordEncoder.matches(currentPassword, user.getPassword())) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Mật khẩu hiện tại không đúng");
        }
        user.setPassword(passwordEncoder.encode(newPassword));
        userRepository.save(user);
        return Map.of("message", "Cập nhật mật khẩu thành công");
    }

    @GetMapping("/favorites/movies")
    public List<Map<String, Object>> favoriteMovies(Authentication authentication) {
        return favoriteMovieService.findFavoriteMovies(currentUser(authentication)).stream()
            .map(ApiMapper::movie)
            .toList();
    }

    @GetMapping("/favorites/movie-ids")
    public List<Long> favoriteMovieIds(Authentication authentication) {
        return favoriteMovieService.findFavoriteMovieIds(currentUser(authentication)).stream().toList();
    }

    @PostMapping("/favorites/movies/{id}/toggle")
    public Map<String, Object> toggleFavoriteMovie(@PathVariable Long id, Authentication authentication) {
        boolean favorite = favoriteMovieService.toggle(currentUser(authentication), id);
        return Map.of(
            "favorite", favorite,
            "message", favorite ? "Đã thêm phim vào yêu thích" : "Đã bỏ phim khỏi yêu thích"
        );
    }

    @GetMapping("/payments")
    public List<Map<String, Object>> payments(@RequestParam(required = false) Long bookingId) {
        if (bookingId != null) {
            return paymentRepository.findByBookingId(bookingId).stream().map(ApiMapper::payment).toList();
        }
        return paymentRepository.findAll().stream().map(ApiMapper::payment).toList();
    }

    @GetMapping("/payments/{id}")
    public Map<String, Object> payment(@PathVariable Long id) {
        return ApiMapper.payment(paymentRepository.findById(id).orElseThrow(() -> notFound("Không tìm thấy thanh toán")));
    }

    @PostMapping("/payments")
    @ResponseStatus(HttpStatus.CREATED)
    public Map<String, Object> createPayment(@RequestBody Map<String, Object> payload) {
        Long bookingId = longValue(payload.get("bookingId"));
        return paymentRepository.findByBookingId(bookingId)
            .map(ApiMapper::payment)
            .orElseThrow(() -> notFound("Không tìm thấy thanh toán của booking"));
    }

    @PostMapping("/payment/vnpay/create")
    public Map<String, Object> createVnpayPayment(@RequestBody Map<String, Object> payload, HttpServletRequest request) {
        Booking booking = bookingRepository.findDetailedById(longValue(payload.get("bookingId")))
            .orElseThrow(() -> notFound("Không tìm thấy booking"));
        BookingSession session = new BookingSession();
        session.setShowtimeId(booking.getShowtime().getId());
        session.setSeatIds(new ArrayList<>(booking.getSeatIds()));
        session.setTotalPrice(booking.getTotalPrice());
        String txnRef = vnpayService.buildTxnRef();
        return Map.of(
            "success", true,
            "paymentUrl", vnpayService.createPaymentUrl(session, request, txnRef),
            "transactionRef", txnRef
        );
    }

    @GetMapping("/payment/vnpay/callback")
    public Map<String, Object> vnpayCallback(@RequestParam Map<String, String> params) {
        boolean valid = vnpayService.isValidSignature(params);
        boolean success = valid && vnpayService.isSuccessful(params);
        return Map.of(
            "success", success,
            "isValidSignature", valid,
            "orderId", string(params.get("vnp_TxnRef"), ""),
            "amount", params.get("vnp_Amount") == null ? 0 : Long.parseLong(params.get("vnp_Amount")) / 100,
            "responseCode", string(params.get("vnp_ResponseCode"), ""),
            "transactionNo", string(params.get("vnp_TransactionNo"), ""),
            "message", success ? "Giao dịch thành công" : "Giao dịch không thành công"
        );
    }

    @GetMapping("/bookings/{id}/qr")
    public Map<String, Object> bookingQr(@PathVariable Long id, Authentication authentication) {
        Booking booking = bookingRepository.findDetailedById(id).orElseThrow(() -> notFound("Không tìm thấy booking"));
        assertBookingVisible(booking, authentication);
        String qrData = booking.getBookingCode();
        return Map.of(
            "success", true,
            "qrCodeUrl", "data:text/plain;base64," + Base64.getEncoder().encodeToString(qrData.getBytes(StandardCharsets.UTF_8)),
            "qrData", ticketData(booking),
            "bookingCode", booking.getBookingCode()
        );
    }

    @GetMapping("/bookings/{id}/ticket")
    public Map<String, Object> bookingTicket(@PathVariable Long id, Authentication authentication) {
        Booking booking = bookingRepository.findDetailedById(id).orElseThrow(() -> notFound("Không tìm thấy booking"));
        assertBookingVisible(booking, authentication);
        return ticketData(booking);
    }

    @GetMapping("/tickets/verify/{bookingCode}")
    public Map<String, Object> verifyTicket(@PathVariable String bookingCode) {
        Booking booking = bookingRepository.findByBookingCode(bookingCode).orElse(null);
        if (booking == null) {
            return Map.of("valid", false, "error", "Không tìm thấy vé");
        }
        Map<String, Object> data = new java.util.LinkedHashMap<>();
        data.put("valid", true);
        data.put("bookingCode", booking.getBookingCode());
        data.put("movieTitle", booking.getShowtime().getMovie().getTitle());
        data.put("theater", booking.getShowtime().getTheater().getName());
        data.put("screen", booking.getShowtime().getScreen().getName());
        data.put("showDate", booking.getShowtime().getDate().toString());
        data.put("showTime", booking.getShowtime().getTime().toString());
        data.put("seats", booking.getSeatIds());
        data.put("isUsed", booking.isUsed());
        data.put("bookingStatus", ApiMapper.bookingStatus(booking.getBookingStatus()));
        data.put("paymentStatus", ApiMapper.paymentStatus(booking.getPaymentStatus()));
        return data;
    }

    @PostMapping("/tickets/use/{bookingCode}")
    @Transactional
    public Map<String, Object> useTicket(@PathVariable String bookingCode, Authentication authentication) {
        if (!isAdmin(authentication)) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Bạn không có quyền sử dụng vé");
        }
        Booking booking = bookingRepository.findByBookingCode(bookingCode).orElseThrow(() -> notFound("Không tìm thấy vé"));
        booking.setUsed(true);
        bookingRepository.save(booking);
        return Map.of("success", true, "message", "Đã xác nhận sử dụng vé");
    }

    @GetMapping("/news")
    public List<Map<String, Object>> news(@RequestParam(required = false) String category, @RequestParam(required = false) String slug, @RequestParam(required = false) String status, @RequestParam(required = false, name = "_limit") Integer limit, Authentication authentication) {
        List<News> source = isAdmin(authentication) ? newsRepository.findAll() : newsRepository.findByStatusOrderByPublishDateDesc("published");
        return source.stream()
            .filter(news -> blank(category) == null || category.equalsIgnoreCase(news.getCategory()))
            .filter(news -> blank(slug) == null || slug.equalsIgnoreCase(news.getSlug()))
            .filter(news -> blank(status) == null || status.equalsIgnoreCase(news.getStatus()))
            .limit(limit == null ? Long.MAX_VALUE : limit)
            .map(ApiMapper::news)
            .toList();
    }

    @GetMapping("/news/{id}")
    public Map<String, Object> newsDetail(@PathVariable Long id) {
        return ApiMapper.news(newsRepository.findById(id).orElseThrow(() -> notFound("Không tìm thấy tin tức")));
    }

    @PostMapping("/news")
    @ResponseStatus(HttpStatus.CREATED)
    public Map<String, Object> createNews(@RequestBody Map<String, Object> payload) {
        return ApiMapper.news(newsRepository.save(newsEntity(null, payload)));
    }

    @PatchMapping("/news/{id}")
    public Map<String, Object> updateNews(@PathVariable Long id, @RequestBody Map<String, Object> payload) {
        return ApiMapper.news(newsRepository.save(newsEntity(id, payload)));
    }

    @DeleteMapping("/news/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteNews(@PathVariable Long id) {
        News news = newsRepository.findById(id).orElseThrow(() -> notFound("Không tìm thấy tin tức"));
        newsRepository.delete(news);
    }

    @GetMapping("/promotions")
    public List<Map<String, Object>> promotions(@RequestParam(required = false) String status) {
        return promotionRepository.findAll().stream()
            .filter(promotion -> blank(status) == null || status.equalsIgnoreCase(promotion.getStatus()))
            .map(ApiMapper::promotion)
            .toList();
    }

    @GetMapping("/promotions/{id}")
    public Map<String, Object> promotion(@PathVariable Long id) {
        return ApiMapper.promotion(promotionRepository.findById(id).orElseThrow(() -> notFound("Không tìm thấy khuyến mãi")));
    }

    @PostMapping("/promotions")
    @ResponseStatus(HttpStatus.CREATED)
    public Map<String, Object> createPromotion(@RequestBody Map<String, Object> payload) {
        return ApiMapper.promotion(promotionRepository.save(promotionEntity(null, payload)));
    }

    @PatchMapping("/promotions/{id}")
    public Map<String, Object> updatePromotion(@PathVariable Long id, @RequestBody Map<String, Object> payload) {
        return ApiMapper.promotion(promotionRepository.save(promotionEntity(id, payload)));
    }

    @DeleteMapping("/promotions/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deletePromotion(@PathVariable Long id) {
        Promotion promotion = promotionRepository.findById(id).orElseThrow(() -> notFound("Không tìm thấy khuyến mãi"));
        promotionRepository.delete(promotion);
    }

    @GetMapping("/banners")
    public List<Map<String, Object>> banners(@RequestParam(required = false) String status) {
        List<Banner> banners = blank(status) == null ? bannerRepository.findAll() : bannerRepository.findByStatusOrderByDisplayOrderAsc(status);
        return banners.stream().map(ApiMapper::banner).toList();
    }

    @GetMapping("/banners/{id}")
    public Map<String, Object> banner(@PathVariable Long id) {
        return ApiMapper.banner(bannerRepository.findById(id).orElseThrow(() -> notFound("Không tìm thấy banner")));
    }

    @PostMapping("/banners")
    @ResponseStatus(HttpStatus.CREATED)
    public Map<String, Object> createBanner(@RequestBody Map<String, Object> payload) {
        return ApiMapper.banner(bannerRepository.save(bannerEntity(null, payload)));
    }

    @PatchMapping("/banners/{id}")
    public Map<String, Object> updateBanner(@PathVariable Long id, @RequestBody Map<String, Object> payload) {
        return ApiMapper.banner(bannerRepository.save(bannerEntity(id, payload)));
    }

    @DeleteMapping("/banners/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteBanner(@PathVariable Long id) {
        Banner banner = bannerRepository.findById(id).orElseThrow(() -> notFound("Không tìm thấy banner"));
        bannerRepository.delete(banner);
    }

    @GetMapping("/ticket_prices")
    public List<Map<String, Object>> ticketPrices(@RequestParam(required = false) String seatType, @RequestParam(required = false) String screenType) {
        String seat = blank(seatType) == null ? "standard" : seatType;
        String screen = blank(screenType) == null ? "2D" : screenType;
        BigDecimal price = "vip".equalsIgnoreCase(seat) ? BigDecimal.valueOf(120000) : BigDecimal.valueOf(80000);
        return List.of(Map.of("id", 1, "seatType", seat, "dayType", "weekday", "screenType", screen, "price", price));
    }

    @GetMapping("/ratings")
    public List<Map<String, Object>> ratings() {
        return List.of();
    }

    @PostMapping("/ratings")
    @ResponseStatus(HttpStatus.CREATED)
    public Map<String, Object> createRating(@RequestBody Map<String, Object> payload, Authentication authentication) {
        return Map.of(
            "id", System.currentTimeMillis(),
            "movieId", longValue(payload.get("movieId")),
            "userId", currentUser(authentication).getId(),
            "userName", currentUser(authentication).getFullName(),
            "rating", intValue(payload.get("rating"), 0),
            "comment", string(payload.get("comment"), ""),
            "createdAt", LocalDateTime.now().toString()
        );
    }

    @GetMapping("/festivals")
    public List<Map<String, Object>> festivals() {
        return List.of();
    }

    @GetMapping("/admin/stats")
    public Map<String, Object> adminStats() {
        return Map.of(
            "totalUsers", userRepository.count(),
            "totalMovies", movieRepository.count(),
            "totalBookings", bookingRepository.count(),
            "totalRevenue", bookingService.calculateTotalRevenue(),
            "activeShowtimes", showtimeRepository.findAll().stream().filter(s -> s.getStatus() == ShowtimeStatus.UPCOMING || s.getStatus() == ShowtimeStatus.NOW_SHOWING).count()
        );
    }

    @GetMapping("/admin/reports/{type}")
    public List<Map<String, Object>> report(@PathVariable String type) {
        return List.of();
    }

    private Genre genreEntity(Long id, Map<String, Object> payload) {
        Genre genre = id == null ? new Genre() : genreRepository.findById(id).orElseThrow(() -> notFound("Không tìm thấy thể loại"));
        if (payload.containsKey("name")) genre.setName(string(payload.get("name"), genre.getName()));
        if (payload.containsKey("slug")) genre.setSlug(string(payload.get("slug"), genre.getSlug()));
        if (payload.containsKey("description")) genre.setDescription(string(payload.get("description"), genre.getDescription()));
        return genre;
    }

    private News newsEntity(Long id, Map<String, Object> payload) {
        News news = id == null ? new News() : newsRepository.findById(id).orElseThrow(() -> notFound("Không tìm thấy tin tức"));
        if (payload.containsKey("title")) news.setTitle(string(payload.get("title"), news.getTitle()));
        if (payload.containsKey("slug")) news.setSlug(string(payload.get("slug"), news.getSlug()));
        if (payload.containsKey("summary")) news.setSummary(string(payload.get("summary"), news.getSummary()));
        if (payload.containsKey("content")) news.setContent(string(payload.get("content"), news.getContent()));
        if (payload.containsKey("author")) news.setAuthor(string(payload.get("author"), news.getAuthor()));
        if (payload.containsKey("category")) news.setCategory(string(payload.get("category"), news.getCategory()));
        if (payload.containsKey("imageUrl")) news.setImageUrl(string(payload.get("imageUrl"), news.getImageUrl()));
        if (payload.containsKey("publishDate")) news.setPublishDate(dateTimeValue(payload.get("publishDate"), news.getPublishDate()));
        if (news.getPublishDate() == null) news.setPublishDate(LocalDateTime.now());
        if (payload.containsKey("status")) news.setStatus(string(payload.get("status"), news.getStatus()));
        if (news.getStatus() == null) news.setStatus("published");
        if (news.getViews() == null) news.setViews(0);
        return news;
    }

    private Promotion promotionEntity(Long id, Map<String, Object> payload) {
        Promotion promotion = id == null ? new Promotion() : promotionRepository.findById(id).orElseThrow(() -> notFound("Không tìm thấy khuyến mãi"));
        if (payload.containsKey("title")) promotion.setTitle(string(payload.get("title"), promotion.getTitle()));
        if (payload.containsKey("description")) promotion.setDescription(string(payload.get("description"), promotion.getDescription()));
        if (payload.containsKey("discount")) promotion.setDiscount(bigDecimal(payload.get("discount"), promotion.getDiscount()));
        if (payload.containsKey("discountType")) promotion.setDiscountType(string(payload.get("discountType"), promotion.getDiscountType()));
        if (payload.containsKey("validFrom")) promotion.setValidFrom(dateTimeValue(payload.get("validFrom"), promotion.getValidFrom()));
        if (payload.containsKey("validTo")) promotion.setValidTo(dateTimeValue(payload.get("validTo"), promotion.getValidTo()));
        if (payload.containsKey("imageUrl")) promotion.setImageUrl(string(payload.get("imageUrl"), promotion.getImageUrl()));
        if (payload.containsKey("terms")) promotion.setTerms(string(payload.get("terms"), promotion.getTerms()));
        if (payload.containsKey("status")) promotion.setStatus(string(payload.get("status"), promotion.getStatus()));
        if (promotion.getStatus() == null) promotion.setStatus("active");
        return promotion;
    }

    private Banner bannerEntity(Long id, Map<String, Object> payload) {
        Banner banner = id == null ? new Banner() : bannerRepository.findById(id).orElseThrow(() -> notFound("Không tìm thấy banner"));
        if (payload.containsKey("type")) banner.setType(string(payload.get("type"), banner.getType()));
        if (payload.containsKey("title")) banner.setTitle(string(payload.get("title"), banner.getTitle()));
        if (payload.containsKey("imageUrl")) banner.setImageUrl(string(payload.get("imageUrl"), banner.getImageUrl()));
        if (payload.containsKey("link")) banner.setLink(string(payload.get("link"), banner.getLink()));
        if (payload.containsKey("movieId")) {
            String movieId = payload.get("movieId") == null ? null : blank(String.valueOf(payload.get("movieId")));
            banner.setMovie(movieId == null ? null : movieRepository.findById(Long.valueOf(movieId)).orElseThrow(() -> notFound("Không tìm thấy phim")));
        }
        if (payload.containsKey("displayOrder")) banner.setDisplayOrder(intValue(payload.get("displayOrder"), banner.getDisplayOrder()));
        if (payload.containsKey("status")) banner.setStatus(string(payload.get("status"), banner.getStatus()));
        if (banner.getDisplayOrder() == null) banner.setDisplayOrder(0);
        if (banner.getStatus() == null) banner.setStatus("active");
        return banner;
    }

    private MovieForm movieForm(Long id, Map<String, Object> payload) {
        Movie existing = id == null ? null : movieService.getMovie(id);
        MovieForm form = existing == null ? new MovieForm() : movieService.toForm(existing);
        form.setId(id);
        if (payload.containsKey("title")) form.setTitle(string(payload.get("title"), form.getTitle()));
        if (payload.containsKey("englishTitle")) form.setEnglishTitle(string(payload.get("englishTitle"), form.getEnglishTitle()));
        if (payload.containsKey("description")) form.setDescription(string(payload.get("description"), form.getDescription()));
        if (payload.containsKey("director")) form.setDirector(string(payload.get("director"), form.getDirector()));
        if (payload.containsKey("cast")) form.setCastText(String.join(", ", stringList(payload.get("cast"))));
        if (payload.containsKey("genreIds")) form.setGenreIds(stringList(payload.get("genreIds")).stream().map(Long::valueOf).toList());
        if (payload.containsKey("duration")) form.setDuration(intValue(payload.get("duration"), form.getDuration()));
        if (payload.containsKey("releaseDate") && blank(String.valueOf(payload.get("releaseDate"))) != null) form.setReleaseDate(LocalDate.parse(String.valueOf(payload.get("releaseDate"))));
        if (payload.containsKey("rating")) form.setRating(string(payload.get("rating"), form.getRating()));
        if (payload.containsKey("language")) form.setLanguage(string(payload.get("language"), form.getLanguage()));
        if (payload.containsKey("poster")) form.setPosterUrl(string(payload.get("poster"), form.getPosterUrl()));
        if (payload.containsKey("posterUrl")) form.setPosterUrl(string(payload.get("posterUrl"), form.getPosterUrl()));
        if (payload.containsKey("banner")) form.setBannerUrl(string(payload.get("banner"), form.getBannerUrl()));
        if (payload.containsKey("bannerUrl")) form.setBannerUrl(string(payload.get("bannerUrl"), form.getBannerUrl()));
        if (payload.containsKey("logoUrl")) form.setLogoUrl(string(payload.get("logoUrl"), form.getLogoUrl()));
        if (payload.containsKey("trailer")) form.setTrailerUrl(string(payload.get("trailer"), form.getTrailerUrl()));
        if (payload.containsKey("trailerUrl")) form.setTrailerUrl(string(payload.get("trailerUrl"), form.getTrailerUrl()));
        if (payload.containsKey("status")) form.setStatus(string(payload.get("status"), form.getStatus()));
        return form;
    }

    private TheaterForm theaterForm(Long id, Map<String, Object> payload) {
        Theater existing = id == null ? null : theaterService.get(id);
        TheaterForm form = existing == null ? new TheaterForm() : theaterService.toForm(existing);
        form.setId(id);
        if (payload.containsKey("name")) form.setName(string(payload.get("name"), form.getName()));
        if (payload.containsKey("address")) form.setAddress(string(payload.get("address"), form.getAddress()));
        if (payload.containsKey("city")) form.setCity(string(payload.get("city"), form.getCity()));
        if (payload.containsKey("phone")) form.setPhone(string(payload.get("phone"), form.getPhone()));
        if (payload.containsKey("facilities")) form.setFacilities(stringList(payload.get("facilities")));
        if (payload.containsKey("status")) form.setStatus(string(payload.get("status"), form.getStatus()));
        return form;
    }

    private Screen screenEntity(Long id, Map<String, Object> payload) {
        Screen screen = id == null ? new Screen() : screenService.get(id);
        if (payload.containsKey("theaterId")) {
            screen.setTheater(theaterRepository.findById(longValue(payload.get("theaterId"))).orElseThrow(() -> notFound("Không tìm thấy rạp")));
        }
        if (payload.containsKey("name")) screen.setName(string(payload.get("name"), screen.getName()));
        if (payload.containsKey("type")) screen.setType(string(payload.get("type"), screen.getType()));
        if (payload.containsKey("rows")) screen.setRows(intValue(payload.get("rows"), screen.getRows()));
        if (payload.containsKey("seatsPerRow")) screen.setSeatsPerRow(intValue(payload.get("seatsPerRow"), screen.getSeatsPerRow()));
        int totalSeats = intValue(payload.get("totalSeats"), screen.getRows() == null || screen.getSeatsPerRow() == null ? 0 : screen.getRows() * screen.getSeatsPerRow());
        screen.setTotalSeats(totalSeats);
        if (payload.containsKey("status")) screen.setStatus(string(payload.get("status"), screen.getStatus()));
        return screen;
    }

    private ShowtimeForm showtimeForm(Long id, Map<String, Object> payload) {
        Showtime existing = id == null ? null : showtimeService.get(id);
        ShowtimeForm form = existing == null ? new ShowtimeForm() : showtimeService.toForm(existing);
        form.setId(id);
        if (payload.containsKey("movieId")) form.setMovieId(longValue(payload.get("movieId")));
        if (payload.containsKey("theaterId")) form.setTheaterId(longValue(payload.get("theaterId")));
        if (payload.containsKey("screenId")) form.setScreenId(longValue(payload.get("screenId")));
        if (payload.containsKey("date")) form.setDate(LocalDate.parse(String.valueOf(payload.get("date"))));
        if (payload.containsKey("time")) form.setTime(LocalTime.parse(String.valueOf(payload.get("time"))));
        if (payload.containsKey("format")) form.setFormat(string(payload.get("format"), form.getFormat()));
        if (payload.containsKey("language")) form.setLanguage(string(payload.get("language"), form.getLanguage()));
        if (payload.containsKey("price")) form.setPrice(bigDecimal(payload.get("price"), form.getPrice()));
        if (payload.containsKey("availableSeats")) form.setAvailableSeats(intValue(payload.get("availableSeats"), form.getAvailableSeats()));
        if (payload.containsKey("totalSeats")) form.setTotalSeats(intValue(payload.get("totalSeats"), form.getTotalSeats()));
        if (payload.containsKey("status")) form.setStatus(toInternalShowtimeStatus(String.valueOf(payload.get("status"))));
        return form;
    }

    private List<Movie> detailedMovies(List<Movie> movies) {
        if (movies == null || movies.isEmpty()) {
            return List.of();
        }
        Map<Long, Movie> detailedById = new LinkedHashMap<>();
        movieRepository.findAllByIdInWithDetails(movies.stream().map(Movie::getId).toList())
            .forEach(movie -> detailedById.put(movie.getId(), movie));
        return movies.stream()
            .map(movie -> detailedById.getOrDefault(movie.getId(), movie))
            .toList();
    }

    private void assertBookingVisible(Booking booking, Authentication authentication) {
        AppUser user = currentUser(authentication);
        if (!isAdmin(authentication) && !booking.getUser().getId().equals(user.getId())) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Bạn không có quyền xem booking này");
        }
    }

    private Map<String, Object> ticketData(Booking booking) {
        Showtime showtime = booking.getShowtime();
        Movie movie = showtime.getMovie();
        Theater theater = showtime.getTheater();
        Screen screen = showtime.getScreen();
        Map<String, Object> data = new java.util.LinkedHashMap<>();
        data.put("bookingId", booking.getId());
        data.put("bookingCode", booking.getBookingCode());
        data.put("bookingStatus", ApiMapper.bookingStatus(booking.getBookingStatus()));
        data.put("paymentStatus", ApiMapper.paymentStatus(booking.getPaymentStatus()));
        data.put("qrCode", booking.getBookingCode());
        data.put("movieTitle", movie.getTitle());
        data.put("moviePoster", movie.getPosterUrl());
        data.put("movieDuration", movie.getDuration());
        data.put("movieRating", movie.getRating());
        data.put("showDate", showtime.getDate().toString());
        data.put("showTime", showtime.getTime().toString());
        data.put("price", showtime.getPrice());
        data.put("theaterName", theater.getName());
        data.put("theaterAddress", theater.getAddress());
        data.put("screenName", screen.getName());
        data.put("screenType", screen.getType());
        data.put("seats", booking.getSeatIds());
        data.put("totalPrice", booking.getTotalPrice());
        data.put("userName", booking.getUser().getFullName());
        data.put("userEmail", booking.getUser().getEmail());
        data.put("bookingDate", booking.getBookingDate() == null ? "" : booking.getBookingDate().toString());
        return data;
    }

    private AppUser currentUser(Authentication authentication) {
        if (authentication == null || !authentication.isAuthenticated()) {
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Vui lòng đăng nhập");
        }
        return userRepository.findByEmailIgnoreCase(authentication.getName())
            .orElseThrow(() -> new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Vui lòng đăng nhập"));
    }

    private boolean isAdmin(Authentication authentication) {
        return authentication != null && authentication.getAuthorities().stream()
            .anyMatch(authority -> "ROLE_ADMIN".equals(authority.getAuthority()));
    }

    private ResponseStatusException notFound(String message) {
        return new ResponseStatusException(HttpStatus.NOT_FOUND, message);
    }

    private String blank(String value) {
        return value == null || value.isBlank() ? null : value;
    }

    private String string(Object value, String fallback) {
        return value == null ? fallback : String.valueOf(value);
    }

    private Long longValue(Object value) {
        if (value instanceof Number number) {
            return number.longValue();
        }
        return Long.valueOf(String.valueOf(value));
    }

    private Integer intValue(Object value, Integer fallback) {
        if (value == null) {
            return fallback;
        }
        if (value instanceof Number number) {
            return number.intValue();
        }
        return Integer.valueOf(String.valueOf(value));
    }

    private BigDecimal bigDecimal(Object value, BigDecimal fallback) {
        if (value == null) {
            return fallback;
        }
        if (value instanceof Number number) {
            return BigDecimal.valueOf(number.doubleValue());
        }
        return new BigDecimal(String.valueOf(value));
    }

    private LocalDateTime dateTimeValue(Object value, LocalDateTime fallback) {
        if (value == null) {
            return fallback;
        }
        String dateTime = blank(String.valueOf(value));
        return dateTime == null ? fallback : LocalDateTime.parse(dateTime);
    }

    private List<String> stringList(Object value) {
        if (value instanceof List<?> list) {
            return list.stream().map(String::valueOf).toList();
        }
        if (value == null) {
            return new ArrayList<>();
        }
        return List.of(String.valueOf(value));
    }

    private String normalizeRole(String role) {
        String value = role == null ? "USER" : role.replace("ROLE_", "").toUpperCase();
        return "ROLE_" + value;
    }

    private String normalizeUserStatus(String status) {
        return switch (status.toLowerCase()) {
            case "blocked" -> "LOCKED";
            case "inactive" -> "INACTIVE";
            default -> "ACTIVE";
        };
    }

    private String toInternalShowtimeStatus(String status) {
        if (status == null) {
            return "UPCOMING";
        }
        return switch (status.toLowerCase()) {
            case "sold-out" -> "SOLD_OUT";
            case "inactive" -> "CANCELLED";
            case "active" -> "UPCOMING";
            default -> status.toUpperCase();
        };
    }
}
