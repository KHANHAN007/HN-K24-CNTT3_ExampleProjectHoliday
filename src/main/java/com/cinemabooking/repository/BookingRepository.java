package com.cinemabooking.repository;

import com.cinemabooking.model.Booking;
import com.cinemabooking.model.BookingStatus;
import com.cinemabooking.model.PaymentStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Collection;
import java.util.List;
import java.util.Optional;

public interface BookingRepository extends JpaRepository<Booking, Long> {
    @EntityGraph(attributePaths = {"showtime", "showtime.movie", "showtime.theater", "seatIds"})
    List<Booking> findByUserIdOrderByBookingDateDesc(Long userId);

    @EntityGraph(attributePaths = {"user", "showtime", "showtime.movie", "showtime.theater", "showtime.screen", "seatIds"})
    Optional<Booking> findByBookingCode(String bookingCode);

    @EntityGraph(attributePaths = "seatIds")
    List<Booking> findByShowtimeIdAndBookingStatus(Long showtimeId, BookingStatus bookingStatus);

    @Query("""
        select distinct b from Booking b
        join fetch b.user
        join fetch b.showtime st
        join fetch st.movie
        join fetch st.theater
        join fetch st.screen
        left join fetch b.seatIds
        where b.user.id = :userId
        order by b.bookingDate desc
    """)
    List<Booking> findHistoryByUserId(@Param("userId") Long userId);

    @Query("""
        select distinct b from Booking b
        join fetch b.user
        join fetch b.showtime st
        join fetch st.movie
        join fetch st.theater
        join fetch st.screen
        left join fetch b.seatIds
        where b.id = :bookingId
    """)
    Optional<Booking> findDetailedById(@Param("bookingId") Long bookingId);

    @Query("select coalesce(sum(b.totalPrice), 0) from Booking b where b.paymentStatus = :paymentStatus")
    java.math.BigDecimal totalCompletedRevenue(@Param("paymentStatus") PaymentStatus paymentStatus);

    @Query("select count(distinct b.user.id) from Booking b")
    long countDistinctCustomers();

    @Query("""
        select distinct b from Booking b
        join fetch b.user
        join fetch b.showtime st
        join fetch st.movie
        join fetch st.theater
        join fetch st.screen
        left join fetch b.seatIds
        order by b.bookingDate desc
    """)
    List<Booking> findRecentWithDetails();

    @Query("""
        select distinct b from Booking b
        join fetch b.user
        join fetch b.showtime st
        join fetch st.movie
        join fetch st.theater
        join fetch st.screen
        left join fetch b.seatIds
    """)
    List<Booking> findAllWithDetails();

    @EntityGraph(attributePaths = {"user", "showtime", "showtime.movie", "showtime.theater", "showtime.screen", "seatIds"})
    @Query("""
        select distinct b from Booking b
        where (:bookingStatus is null or b.bookingStatus = :bookingStatus)
          and (:paymentStatus is null or b.paymentStatus = :paymentStatus)
          and (
            :query is null
            or lower(b.bookingCode) like lower(concat('%', :query, '%'))
            or lower(b.user.fullName) like lower(concat('%', :query, '%'))
            or lower(b.user.email) like lower(concat('%', :query, '%'))
            or lower(b.showtime.movie.title) like lower(concat('%', :query, '%'))
          )
    """)
    Page<Booking> searchAdmin(
        @Param("query") String query,
        @Param("bookingStatus") BookingStatus bookingStatus,
        @Param("paymentStatus") PaymentStatus paymentStatus,
        Pageable pageable
    );

    boolean existsByUserId(Long userId);

    boolean existsByShowtimeId(Long showtimeId);

    boolean existsByShowtimeMovieId(Long movieId);

    boolean existsByShowtimeScreenId(Long screenId);

    boolean existsByShowtimeTheaterId(Long theaterId);

    boolean existsByShowtimeIdAndBookingStatusIn(Long showtimeId, Collection<BookingStatus> statuses);

    boolean existsByShowtimeMovieIdAndBookingStatusIn(Long movieId, Collection<BookingStatus> statuses);

    boolean existsByShowtimeScreenIdAndBookingStatusIn(Long screenId, Collection<BookingStatus> statuses);

    boolean existsByShowtimeTheaterIdAndBookingStatusIn(Long theaterId, Collection<BookingStatus> statuses);
}
