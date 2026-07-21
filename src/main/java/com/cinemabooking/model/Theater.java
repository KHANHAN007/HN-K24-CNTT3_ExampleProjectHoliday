package com.cinemabooking.model;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import lombok.*;

import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "theaters", indexes = @Index(name = "idx_theaters_city", columnList = "city"))
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
@EqualsAndHashCode(onlyExplicitlyIncluded = true, callSuper = false)
public class Theater extends BaseEntity {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @EqualsAndHashCode.Include
    private Long id;

    @NotBlank
    @Column(nullable = false)
    private String name;

    @NotBlank
    @Column(nullable = false, length = 1000)
    private String address;

    @NotBlank
    @Column(nullable = false)
    private String city;

    private String phone;

    @ElementCollection
    @CollectionTable(name = "theater_facilities", joinColumns = @JoinColumn(name = "theater_id"))
    @Column(name = "facility")
    @Builder.Default
    private List<String> facilities = new ArrayList<>();

    private Double latitude;

    private Double longitude;

    @Builder.Default
    private String status = "active";

    @OneToMany(mappedBy = "theater")
    @Builder.Default
    private List<Screen> screens = new ArrayList<>();
}
