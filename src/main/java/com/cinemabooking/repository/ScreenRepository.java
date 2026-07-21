package com.cinemabooking.repository;

import com.cinemabooking.model.Screen;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface ScreenRepository extends JpaRepository<Screen, Long> {
    @Override
    @EntityGraph(attributePaths = "theater")
    List<Screen> findAll();

    List<Screen> findByTheaterIdOrderByName(Long theaterId);

    boolean existsByTheaterId(Long theaterId);

    @EntityGraph(attributePaths = "theater")
    @Query("""
        select s from Screen s
        where :query is null
           or lower(s.name) like lower(concat('%', :query, '%'))
           or lower(s.type) like lower(concat('%', :query, '%'))
           or lower(s.status) like lower(concat('%', :query, '%'))
           or lower(s.theater.name) like lower(concat('%', :query, '%'))
    """)
    Page<Screen> searchAdmin(@Param("query") String query, Pageable pageable);
}
