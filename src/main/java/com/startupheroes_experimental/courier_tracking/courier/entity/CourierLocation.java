package com.startupheroes_experimental.courier_tracking.courier.entity;

import jakarta.persistence.*;
import lombok.*;

import java.time.Instant;

@Getter
@Setter
@ToString
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Entity
@Table(
        name = "courier_location",
        uniqueConstraints = @UniqueConstraint(
                name = "uq_courier_location_courier_recorded_at",
                columnNames = {"courier_id", "recorded_at"}
        )
)
public class CourierLocation {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "entity_id")
    private Long entityId;

    @ToString.Exclude
    @ManyToOne(fetch = FetchType.LAZY,  optional = false)
    @JoinColumn(name = "courier_id", nullable = false)
    private Courier courier;

    @Column(name = "recorded_at", nullable = false)
    private Instant recordedAt;

    @Builder.Default
    @Column(name = "received_at", nullable = false)
    private Instant receivedAt = Instant.now();

    @Column(name = "latitude", nullable = false)
    private Double lat;

    @Column(name = "longitude", nullable = false)
    private Double lng;
}
