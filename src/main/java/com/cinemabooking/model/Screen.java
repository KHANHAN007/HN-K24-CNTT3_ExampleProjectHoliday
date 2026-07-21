package com.cinemabooking.model;

import jakarta.persistence.*;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import lombok.*;

@Entity
@Table(name = "screens")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
@EqualsAndHashCode(onlyExplicitlyIncluded = true, callSuper = false)
public class Screen extends BaseEntity {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @EqualsAndHashCode.Include
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "theater_id", nullable = false)
    private Theater theater;

    @NotBlank
    @Column(nullable = false)
    private String name;

    private String type;

    @Min(1)
    @Column(name = "seat_rows")
    private Integer rows;

    @Min(1)
    @Column(name = "seats_per_row")
    private Integer seatsPerRow;

    @Column(name = "total_seats")
    private Integer totalSeats;

    @Builder.Default
    private String status = "active";
}
