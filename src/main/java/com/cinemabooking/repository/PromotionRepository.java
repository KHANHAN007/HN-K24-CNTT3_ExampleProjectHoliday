package com.cinemabooking.repository;

import com.cinemabooking.model.Promotion;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface PromotionRepository extends JpaRepository<Promotion, Long> {
    List<Promotion> findByStatusOrderByValidFromDesc(String status);

    @Query("""
        select p from Promotion p
        where (:status is null or p.status = :status)
          and (
            :query is null
            or lower(p.title) like lower(concat('%', :query, '%'))
            or lower(p.description) like lower(concat('%', :query, '%'))
            or lower(p.terms) like lower(concat('%', :query, '%'))
          )
    """)
    Page<Promotion> searchAdmin(@Param("query") String query, @Param("status") String status, Pageable pageable);
}
