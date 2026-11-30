package com.startupheroes_experimental.courier_tracking.store.entity;

import com.startupheroes_experimental.courier_tracking.courier.entity.Courier;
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
@Table(name="store_visit")
public class StoreVisitation {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name="id")
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "courier_id", nullable = false)
    private Courier courier;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "store_id", nullable = false)
    private Store store;

    @Column(name = "visited_latitude", nullable = false)
    private Double visitedLat;

    @Column(name = "visited_longitude", nullable = false)
    private Double visitedLng;

    @Column(name = "visited_time", nullable = false)
    private Instant visitedTime;
}
