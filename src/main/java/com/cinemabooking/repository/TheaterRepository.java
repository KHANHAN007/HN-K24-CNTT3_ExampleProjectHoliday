package com.cinemabooking.repository;

import com.cinemabooking.model.Theater;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface TheaterRepository extends JpaRepository<Theater, Long> {
    @Override
    @EntityGraph(attributePaths = "facilities")
    List<Theater> findAll();

    @Override
    @EntityGraph(attributePaths = "facilities")
    Optional<Theater> findById(Long id);

    @EntityGraph(attributePaths = "facilities")
    List<Theater> findByCityAndStatusOrderByName(String city, String status);

    @EntityGraph(attributePaths = "facilities")
    @Query("""
        select t from Theater t
        where :query is null
           or lower(t.name) like lower(concat('%', :query, '%'))
           or lower(t.address) like lower(concat('%', :query, '%'))
           or lower(t.city) like lower(concat('%', :query, '%'))
           or lower(t.phone) like lower(concat('%', :query, '%'))
    """)
    Page<Theater> searchAdmin(@Param("query") String query, Pageable pageable);
}
