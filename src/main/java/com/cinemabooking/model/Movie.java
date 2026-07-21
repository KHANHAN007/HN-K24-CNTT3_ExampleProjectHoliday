package com.cinemabooking.model;

import jakarta.persistence.*;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import lombok.*;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

@Entity
@Table(
    name = "movies",
    indexes = {
        @Index(name = "idx_movies_status", columnList = "status"),
        @Index(name = "idx_movies_release_date", columnList = "release_date")
    }
)
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
@EqualsAndHashCode(onlyExplicitlyIncluded = true, callSuper = false)
public class Movie extends BaseEntity {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @EqualsAndHashCode.Include
    private Long id;

    @NotBlank
    @Column(nullable = false)
    private String title;

    @Column(name = "english_title")
    private String englishTitle;

    @Column(length = 4000)
    private String description;

    private String director;

    @ElementCollection
    @CollectionTable(name = "movie_cast_members", joinColumns = @JoinColumn(name = "movie_id"))
    @Column(name = "cast_member", length = 1000)
    @Builder.Default
    private List<String> castMembers = new ArrayList<>();

    @ManyToMany(fetch = FetchType.LAZY)
    @JoinTable(
        name = "movie_genres",
        joinColumns = @JoinColumn(name = "movie_id"),
        inverseJoinColumns = @JoinColumn(name = "genre_id")
    )
    @Builder.Default
    private Set<Genre> genres = new LinkedHashSet<>();

    @Min(1)
    private Integer duration;

    @Column(name = "release_date")
    private LocalDate releaseDate;

    @Column(name = "age_rating")
    private String rating;

    private String language;

    @Column(name = "poster_url", length = 1000)
    private String posterUrl;

    @Column(name = "banner_url", length = 1000)
    private String bannerUrl;

    @Column(name = "logo_url", length = 1000)
    private String logoUrl;

    @Column(name = "trailer_url", length = 1000)
    private String trailerUrl;

    @Builder.Default
    private String status = "now-showing";

    @Builder.Default
    private Integer views = 0;

    public String getPoster() {
        return posterUrl;
    }

    public String getBanner() {
        return bannerUrl;
    }

    public String getLogo() {
        return logoUrl;
    }

    public String getGenreText() {
        return genres.stream().map(Genre::getName).collect(Collectors.joining(", "));
    }

    public String getCastText() {
        return String.join(", ", castMembers);
    }
}
