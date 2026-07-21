package com.cinemabooking.repository;

import com.cinemabooking.model.Banner;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface BannerRepository extends JpaRepository<Banner, Long> {
    @EntityGraph(attributePaths = "movie")
    List<Banner> findByStatusOrderByDisplayOrderAsc(String status);

    @Override
    @EntityGraph(attributePaths = "movie")
    List<Banner> findAll();

    boolean existsByMovieId(Long movieId);

    @EntityGraph(attributePaths = "movie")
    @Query("""
        select b from Banner b
        where :query is null
           or lower(b.title) like lower(concat('%', :query, '%'))
           or lower(b.type) like lower(concat('%', :query, '%'))
           or lower(b.status) like lower(concat('%', :query, '%'))
           or lower(b.movie.title) like lower(concat('%', :query, '%'))
    """)
    Page<Banner> searchAdmin(@Param("query") String query, Pageable pageable);
}
