package com.startupheroes_experimental.courier_tracking.courier.entity;

import jakarta.persistence.*;
import lombok.*;

import java.time.Instant;
import java.time.temporal.ChronoUnit;

@Getter
@Setter
@ToString
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Entity
@Table(name="courier")
public class Courier {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name="courier_id")
    private Long courierId;

    @Column(name="full_name", nullable=false)
    private String fullName;

    @Builder.Default
    @Column(name="total_travel_distance", nullable=false)
    private Double totalTravelDistance = 0.0;

    @Column(name="last_lat", nullable=false)
    private Double lastLat;

    @Column(name="last_lng", nullable=false)
    private Double lastLng;

    @Builder.Default
    @Column(name="last_time", nullable=false)
    private Instant lastTime = Instant.now().truncatedTo(ChronoUnit.MICROS);
}
