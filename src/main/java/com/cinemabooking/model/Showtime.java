package com.cinemabooking.model;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PositiveOrZero;
import lombok.*;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;

@Entity
@Table(
    name = "showtimes",
    indexes = {
        @Index(name = "idx_showtimes_movie_date", columnList = "movie_id,show_date"),
        @Index(name = "idx_showtimes_theater_date", columnList = "theater_id,show_date")
    }
)
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
@EqualsAndHashCode(onlyExplicitlyIncluded = true, callSuper = false)
public class Showtime extends BaseEntity {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @EqualsAndHashCode.Include
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "movie_id", nullable = false)
    private Movie movie;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "theater_id", nullable = false)
    private Theater theater;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "screen_id", nullable = false)
    private Screen screen;

    @NotNull
    @Column(name = "show_date", nullable = false)
    private LocalDate date;

    @NotNull
    @Column(name = "show_time", nullable = false)
    private LocalTime time;

    @Column(name = "cleaning_time_minutes")
    @Builder.Default
    private Integer cleaningTimeMinutes = 15;

    @Builder.Default
    private String format = "2D";

    @Builder.Default
    private String language = "Phụ đề Việt";

    @PositiveOrZero
    @Builder.Default
    private BigDecimal price = BigDecimal.valueOf(80000);

    @Column(name = "available_seats")
    private Integer availableSeats;

    @Column(name = "total_seats")
    private Integer totalSeats;

    @Convert(converter = ShowtimeStatusConverter.class)
    @Builder.Default
    private ShowtimeStatus status = ShowtimeStatus.UPCOMING;

    @Version
    private Long version;

    public LocalDateTime getStartDateTime() {
        return LocalDateTime.of(date, time);
    }

    public LocalDateTime getEndDateTime() {
        int durationMinutes = movie != null && movie.getDuration() != null ? movie.getDuration() : 0;
        return getStartDateTime().plusMinutes(durationMinutes);
    }

    public LocalDateTime getRealEndDateTime() {
        return getEndDateTime().plusMinutes(cleaningTimeMinutes == null ? 0 : cleaningTimeMinutes);
    }
}
