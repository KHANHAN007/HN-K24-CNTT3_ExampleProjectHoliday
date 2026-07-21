package com.cinemabooking.repository;

import com.cinemabooking.model.AppUser;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Optional;

public interface UserRepository extends JpaRepository<AppUser, Long> {
    Optional<AppUser> findByEmailIgnoreCase(String email);

    boolean existsByEmailIgnoreCase(String email);

    @Query("""
        select u from AppUser u
        where (:role is null or u.role = :role)
          and (:status is null or u.status = :status)
          and (:membershipLevel is null or u.membershipLevel = :membershipLevel)
          and (
            :query is null
            or lower(u.fullName) like lower(concat('%', :query, '%'))
            or lower(u.email) like lower(concat('%', :query, '%'))
            or lower(u.phone) like lower(concat('%', :query, '%'))
          )
    """)
    Page<AppUser> searchAdmin(
        @Param("query") String query,
        @Param("role") String role,
        @Param("status") String status,
        @Param("membershipLevel") String membershipLevel,
        Pageable pageable
    );
}
