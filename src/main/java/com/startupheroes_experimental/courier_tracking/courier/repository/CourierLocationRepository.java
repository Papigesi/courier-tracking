package com.startupheroes_experimental.courier_tracking.courier.repository;

import com.startupheroes_experimental.courier_tracking.courier.entity.CourierLocation;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.Instant;
import java.util.Optional;

@Repository
public interface CourierLocationRepository extends JpaRepository<CourierLocation, Long> {
    @Query(value = """
        SELECT *
        FROM courier_location
        WHERE courier_id = :courierId
        AND recorded_at < :recordedAt
        ORDER BY recorded_at DESC
        LIMIT 1
        """, nativeQuery = true)
    Optional<CourierLocation> findPreviousLocation(
            @Param("courierId") Long courierId,
            @Param("recordedAt") Instant recordedAt
    );

    @Query(value = """
        SELECT *
        FROM courier_location
        WHERE courier_id = :courierId
        AND recorded_at > :recordedAt
        ORDER BY recorded_at
        LIMIT 1
        """, nativeQuery = true)
    Optional<CourierLocation> findNextLocation(
            @Param("courierId") Long courierId,
            @Param("recordedAt") Instant recordedAt
    );

    // To ensure that same courierId and timestamp data are stored only once
    boolean existsByCourier_CourierIdAndRecordedAt(
            Long courierId,
            Instant recordedAt
    );
}
