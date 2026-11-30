package com.startupheroes_experimental.courier_tracking.store.repository;

import com.startupheroes_experimental.courier_tracking.store.entity.StoreVisitation;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.time.Instant;
import java.util.Optional;

/*
    This interface implemented to store all couriers
    located within a 100-meter radius of Migros stores
    into database.
 */

@Repository
public interface StoreVisitationRepository extends JpaRepository<StoreVisitation, Long> {
    @Query(value = """
    SELECT *
    FROM store_visit
    WHERE courier_id = :courierId
    AND store_id = :storeId
    AND visited_time <= :time
    ORDER BY visited_time DESC
    LIMIT 1
    """, nativeQuery = true)
    Optional<StoreVisitation> findLastVisit(
            Long courierId,
            Long storeId,
            Instant time
    );
}
