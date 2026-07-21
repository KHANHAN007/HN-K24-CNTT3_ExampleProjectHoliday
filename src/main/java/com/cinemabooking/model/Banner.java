package com.cinemabooking.model;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "banners", indexes = @Index(name = "idx_banners_status_order", columnList = "status,display_order"))
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
@EqualsAndHashCode(onlyExplicitlyIncluded = true, callSuper = false)
public class Banner extends BaseEntity {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @EqualsAndHashCode.Include
    private Long id;

    private String type;

    private String title;

    @Column(name = "image_url", length = 1000)
    private String imageUrl;

    @Column(length = 1000)
    private String link;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "movie_id")
    private Movie movie;

    @Column(name = "display_order")
    @Builder.Default
    private Integer displayOrder = 0;

    @Builder.Default
    private String status = "active";

    public String getDisplayImageUrl() {
        if ("movie".equals(type) && movie != null) {
            String movieBanner = movie.getBannerUrl();
            return movieBanner == null || movieBanner.isBlank() ? movie.getPosterUrl() : movieBanner;
        }
        return imageUrl;
    }
}
