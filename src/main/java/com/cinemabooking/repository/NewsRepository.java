package com.cinemabooking.repository;

import com.cinemabooking.model.News;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface NewsRepository extends JpaRepository<News, Long> {
    List<News> findByStatusOrderByPublishDateDesc(String status);

    Optional<News> findBySlug(String slug);

    @Query("""
        select n from News n
        where (:status is null or n.status = :status)
          and (
            :query is null
            or lower(n.title) like lower(concat('%', :query, '%'))
            or lower(n.summary) like lower(concat('%', :query, '%'))
            or lower(n.category) like lower(concat('%', :query, '%'))
            or lower(n.author) like lower(concat('%', :query, '%'))
          )
    """)
    Page<News> searchAdmin(@Param("query") String query, @Param("status") String status, Pageable pageable);
}
