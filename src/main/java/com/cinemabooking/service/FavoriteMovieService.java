package com.cinemabooking.service;

import com.cinemabooking.model.AppUser;
import com.cinemabooking.model.Movie;
import com.cinemabooking.repository.MovieRepository;
import jakarta.persistence.EntityNotFoundException;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.sql.Timestamp;
import java.time.Instant;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

@Service
public class FavoriteMovieService {

    private final JdbcTemplate jdbcTemplate;
    private final MovieRepository movieRepository;

    public FavoriteMovieService(JdbcTemplate jdbcTemplate, MovieRepository movieRepository) {
        this.jdbcTemplate = jdbcTemplate;
        this.movieRepository = movieRepository;
    }

    public Set<Long> findFavoriteMovieIds(AppUser user) {
        if (user == null || user.getId() == null) {
            return Set.of();
        }
        return jdbcTemplate.queryForList(
                "select movie_id from user_favorite_movies where user_id = ?",
                Long.class,
                user.getId()
            )
            .stream()
            .collect(Collectors.toSet());
    }

    public List<Movie> findFavoriteMovies(AppUser user) {
        Set<Long> movieIds = findFavoriteMovieIds(user);
        if (movieIds.isEmpty()) {
            return List.of();
        }
        return movieRepository.findAllByIdInWithDetails(movieIds);
    }

    public boolean isFavorite(AppUser user, Long movieId) {
        if (user == null || user.getId() == null || movieId == null) {
            return false;
        }
        Integer count = jdbcTemplate.queryForObject(
            "select count(*) from user_favorite_movies where user_id = ? and movie_id = ?",
            Integer.class,
            user.getId(),
            movieId
        );
        return count != null && count > 0;
    }

    @Transactional
    public boolean toggle(AppUser user, Long movieId) {
        if (user == null || user.getId() == null) {
            throw new IllegalArgumentException("Bạn cần đăng nhập để thêm phim yêu thích");
        }
        if (!movieRepository.existsById(movieId)) {
            throw new EntityNotFoundException("Không tìm thấy phim");
        }
        if (isFavorite(user, movieId)) {
            jdbcTemplate.update(
                "delete from user_favorite_movies where user_id = ? and movie_id = ?",
                user.getId(),
                movieId
            );
            return false;
        }
        jdbcTemplate.update(
            "insert into user_favorite_movies (user_id, movie_id, created_at) values (?, ?, ?)",
            user.getId(),
            movieId,
            Timestamp.from(Instant.now())
        );
        return true;
    }
}
