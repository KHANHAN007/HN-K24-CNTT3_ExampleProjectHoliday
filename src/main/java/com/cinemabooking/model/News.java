package com.cinemabooking.model;

import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDateTime;

@Entity
@Table(name = "news", indexes = @Index(name = "idx_news_status_publish_date", columnList = "status,publish_date"))
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
@EqualsAndHashCode(onlyExplicitlyIncluded = true, callSuper = false)
public class News extends BaseEntity {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @EqualsAndHashCode.Include
    private Long id;

    private String title;

    private String slug;

    @Column(length = 1000)
    private String summary;

    @Column(length = 10000)
    private String content;

    private String author;

    private String category;

    @Column(name = "image_url", length = 1000)
    private String imageUrl;

    @Column(name = "publish_date")
    private LocalDateTime publishDate;

    @Builder.Default
    private String status = "published";

    @Builder.Default
    private Integer views = 0;
}
