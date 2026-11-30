package com.startupheroes_experimental.courier_tracking.courier.repository;

import com.startupheroes_experimental.courier_tracking.courier.entity.Courier;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface CourierRepository extends JpaRepository<Courier, Long> {
    // Being Used locking mechanism to ensure that data belonging to the same courier is processed sequentially, no lost update allowed
    // Different courier data can be processed in parallel
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("""
        SELECT c
        FROM Courier c
        WHERE c.courierId = :courierId
        """)
    Optional<Courier> findByIdForUpdate(@Param("courierId") Long courierId);
}
