package com.cinemabooking.repository;

import com.cinemabooking.model.Showtime;
import com.cinemabooking.model.ShowtimeStatus;
import jakarta.persistence.LockModeType;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

public interface ShowtimeRepository extends JpaRepository<Showtime, Long> {
    @Override
    @EntityGraph(attributePaths = {"movie", "theater", "screen"})
    List<Showtime> findAll();

    @EntityGraph(attributePaths = {"movie", "theater", "screen"})
    @Query("select s from Showtime s where s.id = :id")
    Optional<Showtime> findDetailedById(@Param("id") Long id);

    @EntityGraph(attributePaths = {"movie", "theater", "screen"})
    List<Showtime> findByMovieIdAndStatusOrderByDateAscTimeAsc(Long movieId, ShowtimeStatus status);

    @EntityGraph(attributePaths = {"movie", "theater", "screen"})
    List<Showtime> findByMovieIdAndDateAndStatusOrderByTimeAsc(Long movieId, LocalDate date, ShowtimeStatus status);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select s from Showtime s join fetch s.screen join fetch s.movie join fetch s.theater where s.id = :id")
    Optional<Showtime> findForBooking(@Param("id") Long id);

    @Query(value = """
        select count(s.id)
        from showtimes s
        join movies m on m.id = s.movie_id
        where s.screen_id = :screenId
          and (:excludeId is null or s.id <> :excludeId)
          and timestamp(s.show_date, s.show_time) < :newRealEndTime
          and timestampadd(
                minute,
                coalesce(m.duration, 0) + coalesce(s.cleaning_time_minutes, 0),
                timestamp(s.show_date, s.show_time)
              ) > :newStartTime
        """, nativeQuery = true)
    long countConflicts(
        @Param("screenId") Long screenId,
        @Param("excludeId") Long excludeId,
        @Param("newStartTime") LocalDateTime newStartTime,
        @Param("newRealEndTime") LocalDateTime newRealEndTime
    );

    @Query("select s from Showtime s where s.status in :statuses")
    List<Showtime> findByStatusIn(@Param("statuses") List<ShowtimeStatus> statuses);

    @EntityGraph(attributePaths = {"movie", "theater", "screen"})
    @Query("""
        select s from Showtime s
        where (:movieId is null or s.movie.id = :movieId)
          and (:theaterId is null or s.theater.id = :theaterId)
          and (:status is null or s.status = :status)
          and (:date is null or s.date = :date)
          and (
            :query is null
            or lower(s.movie.title) like lower(concat('%', :query, '%'))
            or lower(s.theater.name) like lower(concat('%', :query, '%'))
            or lower(s.screen.name) like lower(concat('%', :query, '%'))
            or lower(s.format) like lower(concat('%', :query, '%'))
            or lower(s.language) like lower(concat('%', :query, '%'))
          )
    """)
    Page<Showtime> searchAdmin(
        @Param("query") String query,
        @Param("movieId") Long movieId,
        @Param("theaterId") Long theaterId,
        @Param("status") ShowtimeStatus status,
        @Param("date") LocalDate date,
        Pageable pageable
    );

    boolean existsByMovieId(Long movieId);

    @Query(value = """
        select count(s.id)
        from showtimes s
        where s.movie_id = :movieId
          and timestamp(s.show_date, s.show_time) >= :now
          and coalesce(s.status, 'UPCOMING') not in ('ENDED', 'CANCELLED')
        """, nativeQuery = true)
    long countFutureBookableByMovieId(@Param("movieId") Long movieId, @Param("now") LocalDateTime now);

    boolean existsByScreenId(Long screenId);

    boolean existsByTheaterId(Long theaterId);
}
