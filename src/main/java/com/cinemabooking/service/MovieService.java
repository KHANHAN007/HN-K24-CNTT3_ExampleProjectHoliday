package com.cinemabooking.service;

import com.cinemabooking.model.BookingStatus;
import com.cinemabooking.model.Genre;
import com.cinemabooking.model.Movie;
import com.cinemabooking.dto.MovieForm;
import com.cinemabooking.exception.BusinessException;
import com.cinemabooking.repository.*;
import jakarta.persistence.EntityNotFoundException;
import jakarta.transaction.Transactional;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;

@Service
public class MovieService {

    private final MovieRepository movieRepository;
    private final GenreRepository genreRepository;
    private final ShowtimeRepository showtimeRepository;
    private final BookingRepository bookingRepository;
    private final BannerRepository bannerRepository;

    public MovieService(
        MovieRepository movieRepository,
        GenreRepository genreRepository,
        ShowtimeRepository showtimeRepository,
        BookingRepository bookingRepository,
        BannerRepository bannerRepository
    ) {
        this.movieRepository = movieRepository;
        this.genreRepository = genreRepository;
        this.showtimeRepository = showtimeRepository;
        this.bookingRepository = bookingRepository;
        this.bannerRepository = bannerRepository;
    }

    public List<Movie> findHomeMovies(String status, int limit) {
        syncDerivedStatuses();
        return movieRepository.findByStatusOrderByReleaseDateDesc(status).stream().limit(limit).toList();
    }

    public List<Movie> search(String status, Long genreId, String query) {
        syncDerivedStatuses();
        String normalizedQuery = query == null || query.isBlank() ? null : query.trim();
        return movieRepository.search(status, genreId, normalizedQuery);
    }

    public List<Movie> findAll() {
        syncDerivedStatuses();
        return movieRepository.findAll();
    }

    public long countAll() {
        return movieRepository.count();
    }

    @Transactional(Transactional.TxType.SUPPORTS)
    public Movie getMovie(Long id) {
        return movieRepository.findDetailedById(id)
            .orElseThrow(() -> new EntityNotFoundException("Không tìm thấy phim"));
    }

    @Transactional
    public Movie save(MovieForm form) {
        Movie movie = form.getId() == null
            ? new Movie()
            : movieRepository.findById(form.getId()).orElseThrow(() -> new EntityNotFoundException("Không tìm thấy phim"));
        String posterUrl = storeMovieImage(form.getPosterFile());
        String bannerUrl = storeMovieImage(form.getBannerFile());
        String logoUrl = storeMovieImage(form.getLogoFile());

        movie.setTitle(form.getTitle());
        movie.setEnglishTitle(form.getEnglishTitle());
        movie.setDescription(form.getDescription());
        movie.setDirector(form.getDirector());
        replaceCastMembers(movie, parseCast(form.getCastText()));
        replaceGenres(movie, loadGenres(form.getGenreIds()));
        movie.setDuration(form.getDuration());
        movie.setReleaseDate(form.getReleaseDate());
        movie.setRating(form.getRating());
        movie.setLanguage(form.getLanguage());
        movie.setPosterUrl(posterUrl != null ? posterUrl : form.getPosterUrl());
        movie.setBannerUrl(bannerUrl != null ? bannerUrl : form.getBannerUrl());
        movie.setLogoUrl(logoUrl != null ? logoUrl : form.getLogoUrl());
        movie.setTrailerUrl(form.getTrailerUrl());
        movie.setStatus(resolveStatusForSave(movie.getId(), form.getStatus()));
        if (movie.getViews() == null) {
            movie.setViews(0);
        }
        return movieRepository.save(movie);
    }

    @Transactional
    public void delete(Long id) {
        Movie movie = movieRepository.findById(id)
            .orElseThrow(() -> new EntityNotFoundException("Không tìm thấy phim"));
        if (bookingRepository.existsByShowtimeMovieIdAndBookingStatusIn(id, EnumSet.of(BookingStatus.PAID, BookingStatus.PENDING))) {
            throw new BusinessException("Không thể xóa phim này vì đã có vé/booking đang hoạt động.");
        }
        if (bookingRepository.existsByShowtimeMovieId(id)) {
            throw new BusinessException("Không thể xóa phim này vì đã có lịch sử đặt vé.");
        }
        if (showtimeRepository.existsByMovieId(id)) {
            throw new BusinessException("Không thể xóa phim này vì đã có suất chiếu. Hãy xóa hoặc hủy suất chiếu trước.");
        }
        if (bannerRepository.existsByMovieId(id)) {
            throw new BusinessException("Không thể xóa phim này vì đang được gắn với banner.");
        }
        movieRepository.delete(movie);
    }

    public MovieForm toForm(Movie movie) {
        MovieForm form = new MovieForm();
        form.setId(movie.getId());
        form.setTitle(movie.getTitle());
        form.setEnglishTitle(movie.getEnglishTitle());
        form.setDescription(movie.getDescription());
        form.setDirector(movie.getDirector());
        form.setCastText(movie.getCastText());
        form.setGenreIds(movie.getGenres().stream()
            .map(Genre::getId)
            .collect(Collectors.toCollection(ArrayList::new)));
        form.setDuration(movie.getDuration());
        form.setReleaseDate(movie.getReleaseDate());
        form.setRating(movie.getRating());
        form.setLanguage(movie.getLanguage());
        form.setPosterUrl(movie.getPosterUrl());
        form.setBannerUrl(movie.getBannerUrl());
        form.setLogoUrl(movie.getLogoUrl());
        form.setTrailerUrl(movie.getTrailerUrl());
        form.setStatus(movie.getStatus());
        return form;
    }

    public boolean hasFutureBookableShowtimes(Long movieId) {
        return movieId != null && showtimeRepository.countFutureBookableByMovieId(movieId, LocalDateTime.now()) > 0;
    }

    @Transactional
    public void syncMovieStatus(Long movieId) {
        if (movieId == null) {
            return;
        }
        Movie movie = movieRepository.findById(movieId)
            .orElseThrow(() -> new EntityNotFoundException("Không tìm thấy phim"));
        String nextStatus = hasFutureBookableShowtimes(movieId) ? "now-showing" : "coming-soon";
        if (!nextStatus.equals(movie.getStatus())) {
            movie.setStatus(nextStatus);
            movieRepository.save(movie);
        }
    }

    @Transactional
    public void syncDerivedStatuses() {
        for (Movie movie : movieRepository.findAll()) {
            String currentStatus = movie.getStatus();
            String nextStatus = hasFutureBookableShowtimes(movie.getId())
                ? "now-showing"
                : ("ended".equals(currentStatus) ? "ended" : "coming-soon");
            if (!nextStatus.equals(currentStatus)) {
                movie.setStatus(nextStatus);
                movieRepository.save(movie);
            }
        }
    }

    private String resolveStatusForSave(Long movieId, String requestedStatus) {
        boolean hasFutureShowtimes = hasFutureBookableShowtimes(movieId);
        if (hasFutureShowtimes) {
            if ("ended".equals(requestedStatus)) {
                throw new BusinessException("Không thể chuyển phim sang ngừng chiếu khi còn suất chiếu trong thời gian tới.");
            }
            return "now-showing";
        }
        return "ended".equals(requestedStatus) ? "ended" : "coming-soon";
    }

    private List<String> parseCast(String castText) {
        if (castText == null || castText.isBlank()) {
            return new ArrayList<>();
        }
        return Arrays.stream(castText.split(","))
            .map(String::trim)
            .filter(value -> !value.isBlank())
            .collect(Collectors.toCollection(ArrayList::new));
    }

    private Set<Genre> loadGenres(List<Long> genreIds) {
        if (genreIds == null || genreIds.isEmpty()) {
            return new LinkedHashSet<>();
        }
        return new LinkedHashSet<>(genreRepository.findAllById(genreIds));
    }

    private void replaceCastMembers(Movie movie, List<String> castMembers) {
        if (movie.getCastMembers() == null) {
            movie.setCastMembers(new ArrayList<>());
        }
        movie.getCastMembers().clear();
        movie.getCastMembers().addAll(castMembers);
    }

    private void replaceGenres(Movie movie, Set<Genre> genres) {
        if (movie.getGenres() == null) {
            movie.setGenres(new LinkedHashSet<>());
        }
        movie.getGenres().clear();
        movie.getGenres().addAll(genres);
    }

    private String storeMovieImage(MultipartFile imageFile) {
        if (imageFile == null || imageFile.isEmpty()) {
            return null;
        }
        String contentType = imageFile.getContentType();
        if (contentType == null || !contentType.startsWith("image/")) {
            throw new BusinessException("File ảnh phim không hợp lệ.");
        }
        String originalName = imageFile.getOriginalFilename() == null ? "movie" : imageFile.getOriginalFilename();
        String extension = "";
        int dotIndex = originalName.lastIndexOf('.');
        if (dotIndex >= 0 && dotIndex < originalName.length() - 1) {
            extension = originalName.substring(dotIndex).toLowerCase(Locale.ROOT);
        }
        try {
            Path uploadDir = Paths.get("uploads", "movies").toAbsolutePath().normalize();
            Files.createDirectories(uploadDir);
            String fileName = UUID.randomUUID() + extension;
            imageFile.transferTo(uploadDir.resolve(fileName).normalize());
            return "/uploads/movies/" + fileName;
        } catch (IOException ex) {
            throw new BusinessException("Không thể lưu file ảnh phim.");
        }
    }
}
