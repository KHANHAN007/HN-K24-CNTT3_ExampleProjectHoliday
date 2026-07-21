package com.cinemabooking.controller;

import com.cinemabooking.model.Banner;
import com.cinemabooking.model.AppUser;
import com.cinemabooking.model.Booking;
import com.cinemabooking.model.BookingStatus;
import com.cinemabooking.model.Genre;
import com.cinemabooking.model.Movie;
import com.cinemabooking.model.News;
import com.cinemabooking.model.PaymentStatus;
import com.cinemabooking.model.Promotion;
import com.cinemabooking.model.Screen;
import com.cinemabooking.model.Showtime;
import com.cinemabooking.model.ShowtimeStatus;
import com.cinemabooking.model.Theater;
import com.cinemabooking.dto.AdminUserForm;
import com.cinemabooking.dto.BannerForm;
import com.cinemabooking.dto.GenreForm;
import com.cinemabooking.dto.MovieForm;
import com.cinemabooking.dto.NewsForm;
import com.cinemabooking.dto.PromotionForm;
import com.cinemabooking.dto.RoomForm;
import com.cinemabooking.dto.ShowtimeForm;
import com.cinemabooking.dto.TheaterForm;
import com.cinemabooking.exception.BusinessException;
import com.cinemabooking.exception.FormValidationException;
import com.cinemabooking.repository.BannerRepository;
import com.cinemabooking.repository.BookingRepository;
import com.cinemabooking.repository.GenreRepository;
import com.cinemabooking.repository.MovieRepository;
import com.cinemabooking.repository.NewsRepository;
import com.cinemabooking.repository.PromotionRepository;
import com.cinemabooking.repository.ScreenRepository;
import com.cinemabooking.service.BookingService;
import com.cinemabooking.service.ContentService;
import com.cinemabooking.service.GenreService;
import com.cinemabooking.service.MovieService;
import com.cinemabooking.service.ScreenService;
import com.cinemabooking.service.ShowtimeService;
import com.cinemabooking.service.UserService;
import com.cinemabooking.service.TheaterService;
import jakarta.validation.Valid;
import java.io.IOException;
import java.math.BigDecimal;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.text.Normalizer;
import java.time.LocalDate;
import java.util.Comparator;
import java.util.Locale;
import java.util.List;
import java.util.UUID;
import java.util.function.Function;
import java.util.stream.Collectors;
import org.springframework.stereotype.Controller;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.security.core.Authentication;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
public class AdminController {

    private final MovieService movieService;
    private final TheaterService theaterService;
    private final ShowtimeService showtimeService;
    private final BookingService bookingService;
    private final ContentService contentService;
    private final GenreService genreService;
    private final ScreenService screenService;
    private final UserService userService;
    private final GenreRepository genreRepository;
    private final ScreenRepository screenRepository;
    private final MovieRepository movieRepository;
    private final BookingRepository bookingRepository;
    private final BannerRepository bannerRepository;
    private final NewsRepository newsRepository;
    private final PromotionRepository promotionRepository;

    public AdminController(
            MovieService movieService,
            TheaterService theaterService,
            ShowtimeService showtimeService,
            BookingService bookingService,
            ContentService contentService,
            GenreService genreService,
            ScreenService screenService,
            UserService userService,
            GenreRepository genreRepository,
            ScreenRepository screenRepository,
            MovieRepository movieRepository,
            BookingRepository bookingRepository,
            BannerRepository bannerRepository,
            NewsRepository newsRepository,
            PromotionRepository promotionRepository
    ) {
        this.movieService = movieService;
        this.theaterService = theaterService;
        this.showtimeService = showtimeService;
        this.bookingService = bookingService;
        this.contentService = contentService;
        this.genreService = genreService;
        this.screenService = screenService;
        this.userService = userService;
        this.genreRepository = genreRepository;
        this.screenRepository = screenRepository;
        this.movieRepository = movieRepository;
        this.bookingRepository = bookingRepository;
        this.bannerRepository = bannerRepository;
        this.newsRepository = newsRepository;
        this.promotionRepository = promotionRepository;
    }

    @GetMapping("/admin")
    public String adminRoot() {
        return "redirect:/admin/dashboard";
    }

    @GetMapping("/admin/dashboard")
    public String dashboard(Model model) {
        List<Booking> recentBookings = bookingService.findRecentBookings();
        List<Movie> popularMovies = movieService.findAll().stream()
                .sorted(Comparator.comparing(Movie::getViews, Comparator.nullsLast(Comparator.reverseOrder())))
                .limit(5)
                .toList();
        model.addAttribute("adminTitle", "Dashboard");
        model.addAttribute("totalMovies", movieService.countAll());
        model.addAttribute("totalBookings", bookingService.countAll());
        model.addAttribute("totalRevenue", bookingService.calculateTotalRevenue());
        model.addAttribute("totalUsers", userService.countAll());
        model.addAttribute("recentBookings", recentBookings);
        model.addAttribute("popularMovies", popularMovies);
        return "admin/dashboard";
    }

    @GetMapping("/admin/movies")
    public String movies(
            @RequestParam(required = false) Long editId,
            @RequestParam(required = false) String q,
            @RequestParam(required = false) String status,
            @RequestParam(required = false) Long genreId,
            @RequestParam(required = false) String rating,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            Model model
    ) {
        movieService.syncDerivedStatuses();
        MovieForm form = editId == null ? new MovieForm() : movieService.toForm(movieService.getMovie(editId));
        populateMovieModel(model, form);
        Sort sort = Sort.by(Sort.Direction.DESC, "releaseDate");
        Page<Movie> moviePage = loadPage(page, size, sort, pageable -> movieRepository.searchAdmin(nullIfBlank(q), nullIfBlank(status), genreId, nullIfBlank(rating), pageable));
        model.addAttribute("movies", moviePage.getContent());
        model.addAttribute("pageData", moviePage);
        model.addAttribute("q", q);
        model.addAttribute("statusFilter", status);
        model.addAttribute("genreFilter", genreId);
        model.addAttribute("ratingFilter", rating);
        return "admin/movies";
    }

    @PostMapping("/admin/movies/save")
    public String saveMovie(@Valid @ModelAttribute("movieForm") MovieForm form, BindingResult bindingResult, Model model, RedirectAttributes redirectAttributes) {
        if (bindingResult.hasErrors()) {
            populateMovieModel(model, form);
            model.addAttribute("openMovieModal", true);
            model.addAttribute("openModal", "movieModal");
            return "admin/movies";
        }
        try {
            movieService.save(form);
        } catch (BusinessException ex) {
            bindingResult.reject("movie.invalid", ex.getMessage());
            populateMovieModel(model, form);
            model.addAttribute("openMovieModal", true);
            model.addAttribute("openModal", "movieModal");
            return "admin/movies";
        }
        redirectAttributes.addFlashAttribute("successMessage", "Lưu phim thành công");
        return "redirect:/admin/movies";
    }

    @PostMapping("/admin/movies/{id}/delete")
    public String deleteMovie(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        movieService.delete(id);
        redirectAttributes.addFlashAttribute("successMessage", "Xóa phim thành công");
        return "redirect:/admin/movies";
    }

    @GetMapping("/admin/news")
    public String newsAdmin(
            @RequestParam(required = false) Long editId,
            @RequestParam(required = false) String q,
            @RequestParam(required = false) String status,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            Model model
    ) {
        NewsForm form = editId == null ? new NewsForm() : contentService.toNewsForm(contentService.getNews(editId));
        populateNewsModel(model, form);
        Page<News> newsPage = loadPage(page, size, Sort.by(Sort.Direction.DESC, "publishDate"),
                pageable -> newsRepository.searchAdmin(nullIfBlank(q), nullIfBlank(status), pageable));
        model.addAttribute("newsItems", newsPage.getContent());
        model.addAttribute("pageData", newsPage);
        model.addAttribute("q", q);
        model.addAttribute("statusFilter", status);
        return "admin/news";
    }

    @PostMapping("/admin/news/save")
    public String saveNews(@Valid @ModelAttribute("newsForm") NewsForm form, BindingResult bindingResult, Model model, RedirectAttributes redirectAttributes) {
        if (bindingResult.hasErrors()) {
            populateNewsModel(model, form);
            model.addAttribute("openNewsModal", true);
            model.addAttribute("openModal", "newsModal");
            return "admin/news";
        }
        try {
            contentService.saveNews(form, storeContentImage(form.getImageFile()));
        } catch (IOException ex) {
            bindingResult.reject("news.imageUpload", "Không thể lưu hình ảnh tin tức");
            populateNewsModel(model, form);
            model.addAttribute("openNewsModal", true);
            model.addAttribute("openModal", "newsModal");
            return "admin/news";
        }
        redirectAttributes.addFlashAttribute("successMessage", "Lưu tin tức thành công");
        return "redirect:/admin/news";
    }

    @PostMapping("/admin/news/{id}/delete")
    public String deleteNews(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        contentService.deleteNews(id);
        redirectAttributes.addFlashAttribute("successMessage", "Xóa tin tức thành công");
        return "redirect:/admin/news";
    }

    @GetMapping("/admin/promotions")
    public String promotionsAdmin(
            @RequestParam(required = false) Long editId,
            @RequestParam(required = false) String q,
            @RequestParam(required = false) String status,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            Model model
    ) {
        PromotionForm form = editId == null ? new PromotionForm() : contentService.toPromotionForm(contentService.getPromotion(editId));
        populatePromotionModel(model, form);
        Page<Promotion> promotionPage = loadPage(page, size, Sort.by(Sort.Direction.DESC, "validFrom"),
                pageable -> promotionRepository.searchAdmin(nullIfBlank(q), nullIfBlank(status), pageable));
        model.addAttribute("promotions", promotionPage.getContent());
        model.addAttribute("pageData", promotionPage);
        model.addAttribute("q", q);
        model.addAttribute("statusFilter", status);
        return "admin/promotions";
    }

    @PostMapping("/admin/promotions/save")
    public String savePromotion(@Valid @ModelAttribute("promotionForm") PromotionForm form, BindingResult bindingResult, Model model, RedirectAttributes redirectAttributes) {
        if (bindingResult.hasErrors()) {
            populatePromotionModel(model, form);
            model.addAttribute("openPromotionModal", true);
            model.addAttribute("openModal", "promotionModal");
            return "admin/promotions";
        }
        try {
            contentService.savePromotion(form, storeContentImage(form.getImageFile()));
        } catch (IOException ex) {
            bindingResult.reject("promotion.imageUpload", "Không thể lưu hình ảnh khuyến mãi");
            populatePromotionModel(model, form);
            model.addAttribute("openPromotionModal", true);
            model.addAttribute("openModal", "promotionModal");
            return "admin/promotions";
        }
        redirectAttributes.addFlashAttribute("successMessage", "Lưu khuyến mãi thành công");
        return "redirect:/admin/promotions";
    }

    @PostMapping("/admin/promotions/{id}/delete")
    public String deletePromotion(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        contentService.deletePromotion(id);
        redirectAttributes.addFlashAttribute("successMessage", "Xóa khuyến mãi thành công");
        return "redirect:/admin/promotions";
    }

    @GetMapping("/admin/ticket-prices")
    public String ticketPricesAdmin(
            @RequestParam(required = false) String q,
            @RequestParam(required = false) Long movieId,
            @RequestParam(required = false) Long theaterId,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            Model model
    ) {
        List<Showtime> filteredShowtimes = filterShowtimes(showtimeService.findAll(), q, movieId, theaterId, null, null);
        model.addAttribute("adminTitle", "Quản lý Giá Vé");
        model.addAttribute("showtimes", paginate(filteredShowtimes, page, size).getContent());
        model.addAttribute("pageData", paginate(filteredShowtimes, page, size));
        model.addAttribute("movies", movieService.findAll());
        model.addAttribute("theaters", theaterService.findAll());
        model.addAttribute("q", q);
        model.addAttribute("movieFilter", movieId);
        model.addAttribute("theaterFilter", theaterId);
        return "admin/ticket-prices";
    }

    @GetMapping("/admin/genres")
    public String genres(@RequestParam(required = false) Long editId, @RequestParam(required = false) String q, @RequestParam(defaultValue = "0") int page, @RequestParam(defaultValue = "10") int size, Model model) {
        GenreForm form = editId == null ? new GenreForm() : toGenreForm(genreRepository.findById(editId)
                .orElseThrow(() -> new jakarta.persistence.EntityNotFoundException("Không tìm thấy thể loại")));
        populateGenreModel(model, form);
        Sort sort = Sort.by("name");
        Page<Genre> genrePage = loadPage(page, size, sort, pageable -> genreRepository.searchAdmin(nullIfBlank(q), pageable));
        model.addAttribute("genres", genrePage.getContent());
        model.addAttribute("pageData", genrePage);
        model.addAttribute("q", q);
        return "admin/genres";
    }

    @PostMapping("/admin/genres/save")
    public String saveGenre(@Valid @ModelAttribute("genreRequest") GenreForm form, BindingResult bindingResult, Model model, RedirectAttributes redirectAttributes) {
        rejectDuplicateGenre(form, bindingResult, form.getId());
        if (bindingResult.hasErrors()) {
            populateGenreModel(model, form);
            model.addAttribute("openGenreModal", true);
            model.addAttribute("openModal", "genreModal");
            return "admin/genres";
        }
        Genre genre = form.getId() == null ? new Genre() : genreRepository.findById(form.getId())
                .orElseThrow(() -> new jakarta.persistence.EntityNotFoundException("Không tìm thấy thể loại"));
        saveGenreForm(form, genre);
        redirectAttributes.addFlashAttribute("successMessage", "Lưu thể loại thành công");
        return "redirect:/admin/genres";
    }

    private void rejectDuplicateGenre(GenreForm form, BindingResult bindingResult, Long excludeId) {
        if (form.getName() != null && genreRepository.existsByNameIgnoreCaseAndIdNot(form.getName().trim(), excludeId == null ? 0L : excludeId)) {
            bindingResult.rejectValue("name", "genre.duplicate", "Tên thể loại đã tồn tại");
        }
    }

    private void saveGenreForm(GenreForm form, Genre genre) {
        genre.setName(form.getName().trim());
        genre.setSlug(toSlug(form.getName()));
        genre.setDescription(form.getDescription());
        genreRepository.save(genre);
    }

    @PostMapping("/admin/genres/{id}/delete")
    public String deleteGenre(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        genreService.delete(id);
        redirectAttributes.addFlashAttribute("successMessage", "Xóa thể loại thành công");
        return "redirect:/admin/genres";
    }

    @GetMapping("/admin/rooms")
    public String rooms(@RequestParam(required = false) Long editId, @RequestParam(required = false) String q, @RequestParam(defaultValue = "0") int page, @RequestParam(defaultValue = "10") int size, Model model) {
        RoomForm form = editId == null ? new RoomForm() : toRoomForm(screenRepository.findById(editId)
                .orElseThrow(() -> new jakarta.persistence.EntityNotFoundException("Không tìm thấy phòng chiếu")));
        populateRoomModel(model, form);
        Sort sort = Sort.by("name");
        Page<Screen> roomPage = loadPage(page, size, sort, pageable -> screenRepository.searchAdmin(nullIfBlank(q), pageable));
        model.addAttribute("rooms", roomPage.getContent());
        model.addAttribute("pageData", roomPage);
        model.addAttribute("q", q);
        return "admin/rooms";
    }

    @PostMapping("/admin/rooms/save")
    public String saveRoom(@Valid @ModelAttribute("roomRequest") RoomForm form, BindingResult bindingResult, Model model, RedirectAttributes redirectAttributes) {
        if (bindingResult.hasErrors()) {
            populateRoomModel(model, form);
            model.addAttribute("openRoomModal", true);
            model.addAttribute("openModal", "roomModal");
            return "admin/rooms";
        }
        Screen screen = form.getId() == null ? new Screen() : screenRepository.findById(form.getId())
                .orElseThrow(() -> new jakarta.persistence.EntityNotFoundException("Không tìm thấy phòng chiếu"));
        saveRoomForm(form, screen);
        redirectAttributes.addFlashAttribute("successMessage", "Lưu phòng chiếu thành công");
        return "redirect:/admin/rooms";
    }

    private void saveRoomForm(RoomForm form, Screen screen) {
        screen.setTheater(theaterService.get(form.getTheaterId()));
        screen.setName(form.getName().trim());
        screen.setType(form.getType());
        screen.setRows(form.getRows());
        screen.setSeatsPerRow(form.getSeatsPerRow());
        screen.setTotalSeats(form.getRows() * form.getSeatsPerRow());
        screen.setStatus(form.getStatus());
        screenRepository.save(screen);
    }

    @PostMapping("/admin/rooms/{id}/delete")
    public String deleteRoom(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        screenService.delete(id);
        redirectAttributes.addFlashAttribute("successMessage", "Xóa phòng chiếu thành công");
        return "redirect:/admin/rooms";
    }

    @GetMapping("/admin/users")
    public String users(
            @RequestParam(required = false) Long editId,
            @RequestParam(required = false) String q,
            @RequestParam(required = false) String role,
            @RequestParam(required = false) String status,
            @RequestParam(required = false) String membershipLevel,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            Model model
    ) {
        model.addAttribute("adminTitle", "Quản lý Người Dùng");
        if (editId != null) {
            model.addAttribute("userEditRequest", userService.toForm(userService.get(editId)));
            model.addAttribute("editingId", editId);
            model.addAttribute("openUserModal", true);
            model.addAttribute("openModal", "userEditModal");
        }
        populateUserModel(model);
        Sort sort = Sort.by(Sort.Direction.DESC, "id");
        Page<AppUser> userPage = loadPage(page, size, sort, pageable -> userService.searchAdmin(nullIfBlank(q), nullIfBlank(role), nullIfBlank(status), nullIfBlank(membershipLevel), pageable));
        model.addAttribute("users", userPage.getContent());
        model.addAttribute("pageData", userPage);
        model.addAttribute("q", q);
        model.addAttribute("roleFilter", role);
        model.addAttribute("statusFilter", status);
        model.addAttribute("membershipFilter", membershipLevel);
        return "admin/users";
    }

    @PostMapping("/admin/users/{id}/edit")
    public String updateUser(
            @PathVariable Long id,
            @Valid @ModelAttribute("userEditRequest") AdminUserForm form,
            BindingResult bindingResult,
            Model model,
            RedirectAttributes redirectAttributes,
            Authentication authentication
    ) {
        form.setId(id);
        if (bindingResult.hasErrors()) {
            model.addAttribute("editingId", id);
            model.addAttribute("openUserModal", true);
            model.addAttribute("openModal", "userEditModal");
            populateUserModel(model);
            return "admin/users";
        }
        try {
            userService.updateFromAdmin(form, authentication);
        } catch (BusinessException ex) {
            bindingResult.reject("user.invalid", ex.getMessage());
            model.addAttribute("editingId", id);
            model.addAttribute("openUserModal", true);
            model.addAttribute("openModal", "userEditModal");
            populateUserModel(model);
            return "admin/users";
        }
        redirectAttributes.addFlashAttribute("successMessage", "Cập nhật người dùng thành công");
        return "redirect:/admin/users";
    }

    private void populateUserModel(Model model) {
        if (!model.containsAttribute("userEditRequest")) {
            model.addAttribute("userEditRequest", new AdminUserForm());
        }
        model.addAttribute("users", userService.findAll());
    }

    @GetMapping("/admin/theaters")
    public String theaters(@RequestParam(required = false) Long editId, @RequestParam(required = false) String q, @RequestParam(defaultValue = "0") int page, @RequestParam(defaultValue = "10") int size, Model model) {
        TheaterForm form = editId == null ? new TheaterForm() : theaterService.toForm(theaterService.get(editId));
        populateTheaterModel(model, form);
        Sort sort = Sort.by("name");
        Page<Theater> theaterPage = loadPage(page, size, sort, pageable -> theaterService.searchAdmin(nullIfBlank(q), pageable));
        model.addAttribute("theaters", theaterPage.getContent());
        model.addAttribute("pageData", theaterPage);
        model.addAttribute("q", q);
        return "admin/theaters";
    }

    @PostMapping("/admin/theaters/save")
    public String saveTheater(@Valid @ModelAttribute("theaterForm") TheaterForm form, BindingResult bindingResult, Model model, RedirectAttributes redirectAttributes) {
        if (bindingResult.hasErrors()) {
            populateTheaterModel(model, form);
            model.addAttribute("openTheaterModal", true);
            model.addAttribute("openModal", "theaterModal");
            return "admin/theaters";
        }
        theaterService.save(form);
        redirectAttributes.addFlashAttribute("successMessage", "Lưu rạp thành công");
        return "redirect:/admin/theaters";
    }

    @PostMapping("/admin/theaters/{id}/delete")
    public String deleteTheater(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        theaterService.delete(id);
        redirectAttributes.addFlashAttribute("successMessage", "Xóa rạp thành công");
        return "redirect:/admin/theaters";
    }

    @GetMapping("/admin/showtimes")
    public String showtimes(
            @RequestParam(required = false) Long editId,
            @RequestParam(required = false) String q,
            @RequestParam(required = false) Long movieId,
            @RequestParam(required = false) Long theaterId,
            @RequestParam(required = false) String status,
            @RequestParam(required = false) String date,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            Model model
    ) {
        ShowtimeForm form = editId == null ? new ShowtimeForm() : showtimeService.toForm(showtimeService.get(editId));
        populateShowtimeModel(model, form);
        List<Showtime> filteredShowtimes = new java.util.ArrayList<>(filterShowtimes(showtimeService.findAll(), q, movieId, theaterId, status, date));
        filteredShowtimes.sort(Comparator
                .comparing(Showtime::getDate, Comparator.nullsLast(Comparator.naturalOrder()))
                .thenComparing(Showtime::getTime, Comparator.nullsLast(Comparator.naturalOrder()))
                .reversed());
        Page<Showtime> showtimePage = paginate(filteredShowtimes, page, size);
        model.addAttribute("showtimes", showtimePage.getContent());
        model.addAttribute("pageData", showtimePage);
        model.addAttribute("q", q);
        model.addAttribute("movieFilter", movieId);
        model.addAttribute("theaterFilter", theaterId);
        model.addAttribute("statusFilter", status);
        model.addAttribute("dateFilter", date);
        return "admin/showtimes";
    }

    @PostMapping("/admin/showtimes/save")
    public String saveShowtime(@Valid @ModelAttribute("showtimeForm") ShowtimeForm form, BindingResult bindingResult, Model model, RedirectAttributes redirectAttributes) {
        if (bindingResult.hasErrors()) {
            populateShowtimeModel(model, form);
            model.addAttribute("openShowtimeModal", true);
            model.addAttribute("openModal", "showtimeModal");
            return "admin/showtimes";
        }
        try {
            showtimeService.save(form);
        } catch (FormValidationException ex) {
            if (ex.getField() != null && !ex.getField().isBlank()) {
                bindingResult.rejectValue(ex.getField(), "showtime.invalid", ex.getMessage());
            } else {
                bindingResult.reject("showtime.invalid", ex.getMessage());
            }
            populateShowtimeModel(model, form);
            model.addAttribute("openShowtimeModal", true);
            model.addAttribute("openModal", "showtimeModal");
            return "admin/showtimes";
        } catch (BusinessException | IllegalArgumentException ex) {
            bindingResult.reject("showtime.invalid", ex.getMessage());
            populateShowtimeModel(model, form);
            model.addAttribute("openShowtimeModal", true);
            model.addAttribute("openModal", "showtimeModal");
            return "admin/showtimes";
        }
        redirectAttributes.addFlashAttribute("successMessage", "Lưu suất chiếu thành công");
        return "redirect:/admin/showtimes";
    }

    @PostMapping("/admin/showtimes/{id}/delete")
    public String deleteShowtime(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        showtimeService.delete(id);
        redirectAttributes.addFlashAttribute("successMessage", "Xóa suất chiếu thành công");
        return "redirect:/admin/showtimes";
    }

    @GetMapping("/admin/bookings")
    public String bookings(
            @RequestParam(required = false) String q,
            @RequestParam(required = false) String bookingStatus,
            @RequestParam(required = false) String paymentStatus,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            Model model
    ) {
        model.addAttribute("adminTitle", "Quản lý Đặt Vé");
        List<Booking> filteredBookings = new java.util.ArrayList<>(filterBookings(bookingService.findAllDetailed(), q, bookingStatus, paymentStatus));
        filteredBookings.sort(Comparator.comparing(Booking::getBookingDate, Comparator.nullsLast(Comparator.naturalOrder())).reversed());
        Page<Booking> bookingPage = paginate(filteredBookings, page, size);
        model.addAttribute("bookings", bookingPage.getContent());
        model.addAttribute("pageData", bookingPage);
        model.addAttribute("q", q);
        model.addAttribute("bookingStatusFilter", bookingStatus);
        model.addAttribute("paymentStatusFilter", paymentStatus);
        return "admin/bookings";
    }

    @GetMapping("/admin/bookings/{id}")
    public String bookingDetail(@PathVariable Long id, Model model) {
        model.addAttribute("adminTitle", "Chi Tiết Đặt Vé");
        model.addAttribute("booking", bookingService.getBookingDetailForAdmin(id));
        return "admin/booking-detail";
    }

    @GetMapping("/admin/reports")
    public String reports(@RequestParam(required = false) String q, Model model) {
        model.addAttribute("adminTitle", "Báo Cáo");
        List<Booking> bookings = bookingRepository.findAllWithDetails();
        BigDecimal revenue = bookings.stream()
                .filter(booking -> booking.getPaymentStatus() == PaymentStatus.SUCCESS)
                .map(booking -> booking.getTotalPrice() != null ? booking.getTotalPrice() : BigDecimal.ZERO)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        long confirmed = bookings.stream().filter(booking -> booking.getBookingStatus() == BookingStatus.PAID).count();
        long customers = bookings.stream()
                .map(Booking::getUser)
                .filter(user -> user != null && user.getId() != null)
                .map(AppUser::getId)
                .distinct()
                .count();

        List<RevenueRow> movieRevenue = bookings.stream()
                .filter(booking -> booking.getPaymentStatus() == PaymentStatus.SUCCESS)
                .collect(Collectors.groupingBy(booking -> safeMovieTitle(booking)))
                .entrySet().stream()
                .map(entry -> new RevenueRow(entry.getKey(), entry.getValue().size(), sum(entry.getValue())))
                .filter(row -> isBlank(q) || contains(row.name(), q))
                .sorted(Comparator.comparing(RevenueRow::revenue).reversed())
                .toList();

        List<RevenueRow> theaterRevenue = bookings.stream()
                .filter(booking -> booking.getPaymentStatus() == PaymentStatus.SUCCESS)
                .collect(Collectors.groupingBy(booking -> safeTheaterName(booking)))
                .entrySet().stream()
                .map(entry -> new RevenueRow(entry.getKey(), entry.getValue().size(), sum(entry.getValue())))
                .filter(row -> isBlank(q) || contains(row.name(), q))
                .sorted(Comparator.comparing(RevenueRow::revenue).reversed())
                .toList();

        model.addAttribute("totalRevenue", revenue);
        model.addAttribute("totalBookings", confirmed);
        model.addAttribute("totalCustomers", customers);
        model.addAttribute("growthRate", BigDecimal.ZERO);
        model.addAttribute("movieRevenue", movieRevenue);
        model.addAttribute("theaterRevenue", theaterRevenue);
        model.addAttribute("q", q);
        return "admin/reports";
    }

    @GetMapping("/admin/banners")
    public String banners(@RequestParam(required = false) Long editId, @RequestParam(required = false) String q, @RequestParam(defaultValue = "0") int page, @RequestParam(defaultValue = "10") int size, Model model) {
        BannerForm form = editId == null ? new BannerForm() : toBannerForm(bannerRepository.findById(editId)
                .orElseThrow(() -> new jakarta.persistence.EntityNotFoundException("Không tìm thấy banner")));
        populateBannerModel(model, form);
        Sort sort = Sort.by("displayOrder");
        Page<Banner> bannerPage = loadPage(page, size, sort, pageable -> bannerRepository.searchAdmin(nullIfBlank(q), pageable));
        model.addAttribute("banners", bannerPage.getContent());
        model.addAttribute("pageData", bannerPage);
        model.addAttribute("q", q);
        return "admin/banners";
    }

    @PostMapping("/admin/banners/save")
    public String saveBanner(@Valid @ModelAttribute("bannerForm") BannerForm form, BindingResult bindingResult, Model model, RedirectAttributes redirectAttributes) {
        if (bindingResult.hasErrors()) {
            populateBannerModel(model, form);
            model.addAttribute("openBannerModal", true);
            model.addAttribute("openModal", "bannerModal");
            return "admin/banners";
        }
        Banner banner = form.getId() == null ? new Banner() : bannerRepository.findById(form.getId())
                .orElseThrow(() -> new jakarta.persistence.EntityNotFoundException("Không tìm thấy banner"));
        try {
            saveBannerForm(form, banner);
        } catch (IOException ex) {
            bindingResult.reject("banner.imageUpload", "Không thể lưu file hình ảnh banner");
            populateBannerModel(model, form);
            model.addAttribute("openBannerModal", true);
            model.addAttribute("openModal", "bannerModal");
            return "admin/banners";
        }
        redirectAttributes.addFlashAttribute("successMessage", "Lưu banner thành công");
        return "redirect:/admin/banners";
    }

    private void saveBannerForm(BannerForm form, Banner banner) throws IOException {
        String uploadedImageUrl = storeBannerImage(form.getImageFile());
        banner.setType(form.getType());
        banner.setTitle(form.getTitle());
        banner.setImageUrl(uploadedImageUrl != null ? uploadedImageUrl : form.getImageUrl());
        if (form.getLink() != null) {
            banner.setLink(form.getLink());
        }
        banner.setDisplayOrder(form.getDisplayOrder());
        banner.setStatus(form.getStatus());
        banner.setMovie(form.getMovieId() == null ? null : movieRepository.findById(form.getMovieId()).orElse(null));
        bannerRepository.save(banner);
    }

    private String storeBannerImage(MultipartFile imageFile) throws IOException {
        if (imageFile == null || imageFile.isEmpty()) {
            return null;
        }
        String originalName = imageFile.getOriginalFilename() == null ? "banner" : imageFile.getOriginalFilename();
        String extension = "";
        int dotIndex = originalName.lastIndexOf('.');
        if (dotIndex >= 0 && dotIndex < originalName.length() - 1) {
            extension = originalName.substring(dotIndex).toLowerCase(Locale.ROOT);
        }
        String contentType = imageFile.getContentType();
        if (contentType == null || !contentType.startsWith("image/")) {
            throw new IOException("Invalid image file");
        }
        Path uploadDir = Paths.get("uploads", "banners").toAbsolutePath().normalize();
        Files.createDirectories(uploadDir);
        String fileName = UUID.randomUUID() + extension;
        Path destination = uploadDir.resolve(fileName).normalize();
        imageFile.transferTo(destination);
        return "/uploads/banners/" + fileName;
    }

    private String storeContentImage(MultipartFile imageFile) throws IOException {
        if (imageFile == null || imageFile.isEmpty()) {
            return null;
        }
        String originalName = imageFile.getOriginalFilename() == null ? "content" : imageFile.getOriginalFilename();
        String extension = "";
        int dotIndex = originalName.lastIndexOf('.');
        if (dotIndex >= 0 && dotIndex < originalName.length() - 1) {
            extension = originalName.substring(dotIndex).toLowerCase(Locale.ROOT);
        }
        String contentType = imageFile.getContentType();
        if (contentType == null || !contentType.startsWith("image/")) {
            throw new IOException("Invalid image file");
        }
        Path uploadDir = Paths.get("uploads", "content").toAbsolutePath().normalize();
        Files.createDirectories(uploadDir);
        String fileName = UUID.randomUUID() + extension;
        Path destination = uploadDir.resolve(fileName).normalize();
        imageFile.transferTo(destination);
        return "/uploads/content/" + fileName;
    }

    @PostMapping("/admin/banners/{id}/delete")
    public String deleteBanner(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        contentService.deleteBanner(id);
        redirectAttributes.addFlashAttribute("successMessage", "Xóa banner thành công");
        return "redirect:/admin/banners";
    }

    private void populateMovieModel(Model model, MovieForm form) {
        model.addAttribute("adminTitle", "Quản lý Phim");
        model.addAttribute("movieForm", form);
        model.addAttribute("movieHasFutureShowtimes", movieService.hasFutureBookableShowtimes(form.getId()));
        List<Movie> movies = movieService.findAll();
        model.addAttribute("movies", movies);
        model.addAttribute("pageData", paginate(movies, 0, 10));
        model.addAttribute("genres", genreRepository.findAll());
        model.addAttribute("openMovieModal", form.getId() != null);
        if (form.getId() != null) {
            model.addAttribute("openModal", "movieModal");
        }
    }

    private void populateNewsModel(Model model, NewsForm form) {
        model.addAttribute("adminTitle", "Quản lý Tin Tức");
        model.addAttribute("newsForm", form);
        List<News> newsItems = newsRepository.findAll();
        model.addAttribute("newsItems", newsItems);
        model.addAttribute("pageData", paginate(newsItems, 0, 10));
        model.addAttribute("openNewsModal", form.getId() != null);
        if (form.getId() != null) {
            model.addAttribute("openModal", "newsModal");
        }
    }

    private void populatePromotionModel(Model model, PromotionForm form) {
        model.addAttribute("adminTitle", "Quản lý Khuyến Mãi");
        model.addAttribute("promotionForm", form);
        List<Promotion> promotions = promotionRepository.findAll();
        model.addAttribute("promotions", promotions);
        model.addAttribute("pageData", paginate(promotions, 0, 10));
        model.addAttribute("openPromotionModal", form.getId() != null);
        if (form.getId() != null) {
            model.addAttribute("openModal", "promotionModal");
        }
    }

    private void populateGenreModel(Model model, GenreForm form) {
        model.addAttribute("adminTitle", "Quản lý Thể Loại");
        model.addAttribute("genreRequest", form);
        List<Genre> genres = genreRepository.findAll();
        model.addAttribute("genres", genres);
        model.addAttribute("pageData", paginate(genres, 0, 10));
        model.addAttribute("openGenreModal", form.getId() != null);
        if (form.getId() != null) {
            model.addAttribute("openModal", "genreModal");
        }
    }

    private void populateRoomModel(Model model, RoomForm form) {
        model.addAttribute("adminTitle", "Quản lý Phòng Chiếu");
        model.addAttribute("roomRequest", form);
        List<Screen> rooms = screenRepository.findAll();
        model.addAttribute("rooms", rooms);
        model.addAttribute("pageData", paginate(rooms, 0, 10));
        model.addAttribute("theaters", theaterService.findAll());
        model.addAttribute("openRoomModal", form.getId() != null);
        if (form.getId() != null) {
            model.addAttribute("openModal", "roomModal");
        }
    }

    private void populateTheaterModel(Model model, TheaterForm form) {
        model.addAttribute("adminTitle", "Quản lý Rạp Chiếu");
        model.addAttribute("theaterForm", form);
        model.addAttribute("theaters", theaterService.findAll());
        model.addAttribute("openTheaterModal", form.getId() != null);
        if (form.getId() != null) {
            model.addAttribute("openModal", "theaterModal");
        }
    }

    private void populateShowtimeModel(Model model, ShowtimeForm form) {
        model.addAttribute("adminTitle", "Quản lý Suất Chiếu");
        model.addAttribute("showtimeForm", form);
        List<Showtime> showtimes = showtimeService.findAll();
        model.addAttribute("showtimes", showtimes);
        model.addAttribute("pageData", paginate(showtimes, 0, 10));
        model.addAttribute("movies", movieService.findAll());
        model.addAttribute("theaters", theaterService.findAll());
        model.addAttribute("screens", screenRepository.findAll());
        model.addAttribute("openShowtimeModal", form.getId() != null);
        if (form.getId() != null) {
            model.addAttribute("openModal", "showtimeModal");
        }
    }

    private void populateBannerModel(Model model, BannerForm form) {
        model.addAttribute("adminTitle", "Quản lý Banner");
        model.addAttribute("bannerForm", form);
        List<Banner> banners = contentService.allBanners();
        model.addAttribute("banners", banners);
        model.addAttribute("pageData", paginate(banners, 0, 10));
        model.addAttribute("movies", movieService.findAll());
        model.addAttribute("openBannerModal", form.getId() != null);
        if (form.getId() != null) {
            model.addAttribute("openModal", "bannerModal");
        }
    }

    private BigDecimal sum(List<Booking> bookings) {
        return bookings.stream()
                .map(booking -> booking.getTotalPrice() != null ? booking.getTotalPrice() : BigDecimal.ZERO)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    private String safeMovieTitle(Booking booking) {
        if (booking.getShowtime() == null || booking.getShowtime().getMovie() == null) {
            return "Không xác định";
        }
        return booking.getShowtime().getMovie().getTitle() != null ? booking.getShowtime().getMovie().getTitle() : "Không xác định";
    }

    private String safeTheaterName(Booking booking) {
        if (booking.getShowtime() == null || booking.getShowtime().getTheater() == null) {
            return "Không xác định";
        }
        return booking.getShowtime().getTheater().getName() != null ? booking.getShowtime().getTheater().getName() : "Không xác định";
    }

    private GenreForm toGenreForm(Genre genre) {
        GenreForm form = new GenreForm();
        form.setId(genre.getId());
        form.setName(genre.getName());
        form.setDescription(genre.getDescription());
        return form;
    }

    private RoomForm toRoomForm(Screen screen) {
        RoomForm form = new RoomForm();
        form.setId(screen.getId());
        form.setTheaterId(screen.getTheater().getId());
        form.setName(screen.getName());
        form.setType(screen.getType());
        form.setRows(screen.getRows());
        form.setSeatsPerRow(screen.getSeatsPerRow());
        form.setStatus(screen.getStatus());
        return form;
    }

    private BannerForm toBannerForm(Banner banner) {
        BannerForm form = new BannerForm();
        form.setId(banner.getId());
        form.setType(banner.getType());
        form.setMovieId(banner.getMovie() == null ? null : banner.getMovie().getId());
        form.setTitle(banner.getTitle());
        form.setImageUrl(banner.getImageUrl());
        form.setLink(banner.getLink());
        form.setDisplayOrder(banner.getDisplayOrder());
        form.setStatus(banner.getStatus());
        return form;
    }

    private String toSlug(String value) {
        String normalized = Normalizer.normalize(value == null ? "" : value, Normalizer.Form.NFD)
                .replaceAll("\\p{M}", "")
                .toLowerCase(Locale.ROOT)
                .replaceAll("[^a-z0-9]+", "-")
                .replaceAll("(^-|-$)", "");
        return normalized.isBlank() ? "genre" : normalized;
    }

    private List<Movie> filterMovies(List<Movie> movies, String q, String status, Long genreId, String rating) {
        return movies.stream()
                .filter(movie -> isBlank(q)
                        || contains(movie.getTitle(), q)
                        || contains(movie.getEnglishTitle(), q)
                        || contains(movie.getDirector(), q)
                        || contains(movie.getLanguage(), q))
                .filter(movie -> isBlank(status) || equalsText(movie.getStatus(), status))
                .filter(movie -> isBlank(rating) || equalsText(movie.getRating(), rating))
                .filter(movie -> genreId == null || (movie.getGenres() != null && movie.getGenres().stream().anyMatch(genre -> genreId.equals(genre.getId()))))
                .toList();
    }

    private List<Showtime> filterShowtimes(List<Showtime> showtimes, String q, Long movieId, Long theaterId, String status, String date) {
        return showtimes.stream()
                .filter(showtime -> isBlank(q)
                        || contains(showtime.getMovie() != null ? showtime.getMovie().getTitle() : null, q)
                        || contains(showtime.getTheater() != null ? showtime.getTheater().getName() : null, q)
                        || contains(showtime.getScreen() != null ? showtime.getScreen().getName() : null, q)
                        || contains(showtime.getFormat(), q)
                        || contains(showtime.getLanguage(), q))
                .filter(showtime -> movieId == null || (showtime.getMovie() != null && movieId.equals(showtime.getMovie().getId())))
                .filter(showtime -> theaterId == null || (showtime.getTheater() != null && theaterId.equals(showtime.getTheater().getId())))
                .filter(showtime -> isBlank(status) || (showtime.getStatus() != null && equalsText(showtime.getStatus().name(), status)))
                .filter(showtime -> isBlank(date) || (showtime.getDate() != null && showtime.getDate().toString().equals(date)))
                .toList();
    }

    private List<Booking> filterBookings(List<Booking> bookings, String q, String bookingStatus, String paymentStatus) {
        return bookings.stream()
                .filter(booking -> isBlank(q)
                        || contains(booking.getBookingCode(), q)
                        || contains(booking.getUser() != null ? booking.getUser().getFullName() : null, q)
                        || contains(booking.getUser() != null ? booking.getUser().getEmail() : null, q)
                        || contains(booking.getShowtime() != null && booking.getShowtime().getMovie() != null ? booking.getShowtime().getMovie().getTitle() : null, q)
                        || contains(booking.getSeatIds() != null ? String.join(", ", booking.getSeatIds()) : null, q))
                .filter(booking -> isBlank(bookingStatus) || (booking.getBookingStatus() != null && equalsText(booking.getBookingStatus().name(), bookingStatus)))
                .filter(booking -> isBlank(paymentStatus) || (booking.getPaymentStatus() != null && equalsText(booking.getPaymentStatus().name(), paymentStatus)))
                .toList();
    }

    private List<AppUser> filterUsers(List<AppUser> users, String q, String role, String status, String membershipLevel) {
        return users.stream()
                .filter(user -> isBlank(q)
                        || contains(user.getFullName(), q)
                        || contains(user.getEmail(), q)
                        || contains(user.getPhone(), q))
                .filter(user -> isBlank(role) || equalsText(user.getRole(), role))
                .filter(user -> isBlank(status) || equalsText(user.getStatus(), status))
                .filter(user -> isBlank(membershipLevel) || equalsText(user.getMembershipLevel(), membershipLevel))
                .toList();
    }

    private List<Genre> filterGenres(List<Genre> genres, String q) {
        return genres.stream()
                .filter(genre -> isBlank(q)
                        || contains(genre.getName(), q)
                        || contains(genre.getSlug(), q)
                        || contains(genre.getDescription(), q))
                .toList();
    }

    private List<Screen> filterRooms(List<Screen> rooms, String q) {
        return rooms.stream()
                .filter(room -> isBlank(q)
                        || contains(room.getName(), q)
                        || contains(room.getType(), q)
                        || contains(room.getStatus(), q)
                        || contains(room.getTheater() != null ? room.getTheater().getName() : null, q))
                .toList();
    }

    private List<Theater> filterTheaters(List<Theater> theaters, String q) {
        return theaters.stream()
                .filter(theater -> isBlank(q)
                        || contains(theater.getName(), q)
                        || contains(theater.getAddress(), q)
                        || contains(theater.getCity(), q)
                        || contains(theater.getPhone(), q))
                .toList();
    }

    private List<Banner> filterBanners(List<Banner> banners, String q) {
        return banners.stream()
                .filter(banner -> isBlank(q)
                        || contains(banner.getTitle(), q)
                        || contains(banner.getType(), q)
                        || contains(banner.getStatus(), q)
                        || contains(banner.getMovie() != null ? banner.getMovie().getTitle() : null, q))
                .toList();
    }

    private boolean contains(String value, String keyword) {
        return value != null && normalizeForSearch(value).contains(normalizeForSearch(keyword));
    }

    private boolean equalsText(String value, String expected) {
        return value != null && expected != null && value.equalsIgnoreCase(expected.trim());
    }

    private boolean isBlank(String value) {
        return value == null || value.isBlank();
    }

    private String normalizeForSearch(String value) {
        return Normalizer.normalize(value == null ? "" : value, Normalizer.Form.NFD)
                .replaceAll("\\p{M}", "")
                .toLowerCase(Locale.ROOT)
                .trim();
    }

    private <T> Page<T> paginate(List<T> items, int page, int size) {
        int safeSize = Math.max(1, Math.min(size, 50));
        int total = items == null ? 0 : items.size();
        int maxPage = total == 0 ? 0 : (int) Math.ceil((double) total / safeSize) - 1;
        int safePage = Math.max(0, Math.min(page, maxPage));
        int fromIndex = Math.min(safePage * safeSize, total);
        int toIndex = Math.min(fromIndex + safeSize, total);
        List<T> content = total == 0 ? List.of() : items.subList(fromIndex, toIndex);
        return new PageImpl<>(content, PageRequest.of(safePage, safeSize), total);
    }

    private Pageable pageable(int page, int size, Sort sort) {
        int safePage = Math.max(0, page);
        int safeSize = Math.max(1, Math.min(size, 50));
        return PageRequest.of(safePage, safeSize, sort);
    }

    private <T> Page<T> loadPage(int page, int size, Sort sort, Function<Pageable, Page<T>> loader) {
        Page<T> result = loader.apply(pageable(page, size, sort));
        if (result.getNumberOfElements() == 0 && result.getTotalElements() > 0 && result.getNumber() > 0) {
            return loader.apply(pageable(0, size, sort));
        }
        return result;
    }

    private String nullIfBlank(String value) {
        return value == null || value.isBlank() ? null : value.trim();
    }

    private ShowtimeStatus parseShowtimeStatus(String value) {
        if (value == null || value.isBlank()) {
            return null;
        }
        try {
            return ShowtimeStatus.valueOf(value);
        } catch (IllegalArgumentException ex) {
            return null;
        }
    }

    private BookingStatus parseBookingStatus(String value) {
        if (value == null || value.isBlank()) {
            return null;
        }
        try {
            return BookingStatus.valueOf(value);
        } catch (IllegalArgumentException ex) {
            return null;
        }
    }

    private PaymentStatus parsePaymentStatus(String value) {
        if (value == null || value.isBlank()) {
            return null;
        }
        try {
            return PaymentStatus.valueOf(value);
        } catch (IllegalArgumentException ex) {
            return null;
        }
    }

    private LocalDate parseDate(String value) {
        if (value == null || value.isBlank()) {
            return null;
        }
        try {
            return LocalDate.parse(value);
        } catch (RuntimeException ex) {
            return null;
        }
    }


    public record RevenueRow(String name, int bookings, BigDecimal revenue) {
    }
}
