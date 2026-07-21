package com.cinemabooking.controller;

import com.cinemabooking.model.Movie;
import com.cinemabooking.model.News;
import com.cinemabooking.model.Promotion;
import com.cinemabooking.model.Showtime;
import com.cinemabooking.repository.GenreRepository;
import com.cinemabooking.service.*;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestParam;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Controller
public class HomeController {

    private final MovieService movieService;
    private final TheaterService theaterService;
    private final ShowtimeService showtimeService;
    private final ContentService contentService;
    private final GenreRepository genreRepository;
    private final FavoriteMovieService favoriteMovieService;
    private final UserService userService;

    public HomeController(
        MovieService movieService,
        TheaterService theaterService,
        ShowtimeService showtimeService,
        ContentService contentService,
        GenreRepository genreRepository,
        FavoriteMovieService favoriteMovieService,
        UserService userService
    ) {
        this.movieService = movieService;
        this.theaterService = theaterService;
        this.showtimeService = showtimeService;
        this.contentService = contentService;
        this.genreRepository = genreRepository;
        this.favoriteMovieService = favoriteMovieService;
        this.userService = userService;
    }

    @GetMapping("/")
    public String home(Authentication authentication, Model model) {
        model.addAttribute("banners", contentService.activeBanners().stream()
            .filter(banner -> !"movie".equals(banner.getType()) || banner.getMovie() != null)
            .toList());
        model.addAttribute("nowShowingMovies", movieService.findHomeMovies("now-showing", 12));
        model.addAttribute("comingSoonMovies", movieService.findHomeMovies("coming-soon", 12));
        model.addAttribute("promotions", contentService.activePromotions());
        model.addAttribute("news", contentService.publishedNews().stream().limit(4).toList());
        model.addAttribute("favoriteMovieIds", favoriteMovieService.findFavoriteMovieIds(userService.getCurrentUser(authentication)));
        return "user/home";
    }

    @GetMapping("/movies")
    public String movies(
        @RequestParam(defaultValue = "now-showing") String status,
        @RequestParam(required = false) Long genreId,
        @RequestParam(required = false, name = "search") String query,
        Authentication authentication,
        Model model
    ) {
        model.addAttribute("movies", movieService.search(status, genreId, query));
        model.addAttribute("genres", genreRepository.findAll());
        model.addAttribute("activeStatus", status);
        model.addAttribute("selectedGenre", genreId);
        model.addAttribute("search", query);
        model.addAttribute("today", LocalDate.now());
        model.addAttribute("favoriteMovieIds", favoriteMovieService.findFavoriteMovieIds(userService.getCurrentUser(authentication)));
        return "user/movies";
    }

    @GetMapping({"/movies/{id}", "/movie/{id}"})
    public String movieDetail(
        @PathVariable Long id,
        @RequestParam(required = false)
        @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
        LocalDate date,
        Authentication authentication,
        Model model
    ) {
        Movie movie = movieService.getMovie(id);
        var currentUser = userService.getCurrentUser(authentication);
        List<Showtime> allShowtimes = showtimeService.findByMovie(id);
        List<LocalDate> availableDates = allShowtimes.stream()
            .map(Showtime::getDate)
            .distinct()
            .toList();
        LocalDate selectedDate = date != null
            ? date
            : availableDates.stream().findFirst().orElse(LocalDate.now());
        List<Showtime> showtimes = allShowtimes.stream()
            .filter(showtime -> showtime.getDate().equals(selectedDate))
            .toList();
        Map<String, List<Showtime>> showtimesByTheater = showtimes.stream()
            .collect(Collectors.groupingBy(showtime -> showtime.getTheater().getName(), java.util.LinkedHashMap::new, Collectors.toList()));
        String heroImage = movie.getBannerUrl() == null || movie.getBannerUrl().isBlank()
            ? movie.getPosterUrl()
            : movie.getBannerUrl();
        model.addAttribute("movie", movie);
        model.addAttribute("movieHeroImage", heroImage);
        model.addAttribute("movieDefaultFormat", showtimes.stream().findFirst().map(Showtime::getFormat).orElse("2D"));
        model.addAttribute("availableDates", availableDates);
        model.addAttribute("selectedDate", selectedDate);
        model.addAttribute("showtimes", showtimes);
        model.addAttribute("showtimesByTheater", showtimesByTheater);
        model.addAttribute("isFavorite", favoriteMovieService.isFavorite(currentUser, id));
        model.addAttribute("favoriteMovieIds", favoriteMovieService.findFavoriteMovieIds(currentUser));
        return "user/movie-detail";
    }

    @GetMapping("/cinemas")
    public String cinemas(@RequestParam(required = false, name = "search") String query, Model model) {
        var theaters = theaterService.findAll();
        if (query != null && !query.isBlank()) {
            String q = query.toLowerCase();
            theaters = theaters.stream()
                .filter(theater -> theater.getName().toLowerCase().contains(q)
                    || theater.getAddress().toLowerCase().contains(q)
                    || theater.getCity().toLowerCase().contains(q))
                .toList();
        }
        model.addAttribute("cinemas", theaters);
        model.addAttribute("search", query);
        return "user/cinemas";
    }

    @GetMapping("/news")
    public String news(Model model) {
        model.addAttribute("news", contentService.publishedNews());
        return "user/news";
    }

    @GetMapping("/news/{slug}")
    public String newsDetail(@PathVariable String slug, Model model) {
        News news = contentService.getPublishedNews(slug);
        model.addAttribute("newsItem", news);
        model.addAttribute("relatedNews", contentService.publishedNews().stream()
            .filter(item -> !item.getId().equals(news.getId()))
            .limit(3)
            .toList());
        return "user/news-detail";
    }

    @GetMapping("/promotions")
    public String promotions(Model model) {
        model.addAttribute("promotions", contentService.activePromotions());
        return "user/promotions";
    }

    @GetMapping("/promotions/{id}")
    public String promotionDetail(@PathVariable Long id, Model model) {
        Promotion promotion = contentService.getPromotion(id);
        if (!"active".equals(promotion.getStatus())) {
            return "redirect:/promotions";
        }
        model.addAttribute("promotion", promotion);
        model.addAttribute("relatedPromotions", contentService.activePromotions().stream()
            .filter(item -> !item.getId().equals(promotion.getId()))
            .limit(3)
            .toList());
        return "user/promotion-detail";
    }

    @GetMapping("/ticket-price")
    public String ticketPrice(Model model) {
        BigDecimal standardPrice = BigDecimal.valueOf(80000);
        model.addAttribute("standardPrice", standardPrice);
        model.addAttribute("vipPrice", standardPrice.multiply(BigDecimal.valueOf(1.5)));
        model.addAttribute("showtimes", showtimeService.findAll().stream().limit(8).toList());
        return "user/ticket-price";
    }

    @GetMapping("/festivals")
    public String festivals(Model model) {
        model.addAttribute("news", contentService.publishedNews().stream()
            .filter(item -> item.getCategory() != null && item.getCategory().toLowerCase().contains("sự kiện"))
            .toList());
        model.addAttribute("promotions", contentService.activePromotions().stream().limit(4).toList());
        return "user/festivals";
    }

}
