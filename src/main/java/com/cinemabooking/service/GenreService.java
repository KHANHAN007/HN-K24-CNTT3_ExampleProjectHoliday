package com.cinemabooking.service;

import com.cinemabooking.model.Genre;
import com.cinemabooking.exception.BusinessException;
import com.cinemabooking.repository.GenreRepository;
import com.cinemabooking.repository.MovieRepository;
import jakarta.persistence.EntityNotFoundException;
import jakarta.transaction.Transactional;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class GenreService {

    private final GenreRepository genreRepository;
    private final MovieRepository movieRepository;

    public GenreService(GenreRepository genreRepository, MovieRepository movieRepository) {
        this.genreRepository = genreRepository;
        this.movieRepository = movieRepository;
    }

    public List<Genre> findAll() {
        return genreRepository.findAll();
    }

    public Genre get(Long id) {
        return genreRepository.findById(id)
            .orElseThrow(() -> new EntityNotFoundException("Không tìm thấy thể loại"));
    }

    @Transactional
    public void delete(Long id) {
        Genre genre = get(id);
        if (movieRepository.existsByGenreId(id)) {
            throw new BusinessException("Không thể xóa thể loại này vì đang được gắn với phim.");
        }
        genreRepository.delete(genre);
    }
}
