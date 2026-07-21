package com.cinemabooking.repository;

import com.cinemabooking.model.Genre;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Optional;

public interface GenreRepository extends JpaRepository<Genre, Long> {
    Optional<Genre> findBySlug(String slug);

    boolean existsByNameIgnoreCaseAndIdNot(String name, Long id);

    @Query("""
        select g from Genre g
        where :query is null
           or lower(g.name) like lower(concat('%', :query, '%'))
           or lower(g.slug) like lower(concat('%', :query, '%'))
           or lower(g.description) like lower(concat('%', :query, '%'))
    """)
    Page<Genre> searchAdmin(@Param("query") String query, Pageable pageable);
}
