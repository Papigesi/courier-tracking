package com.startupheroes_experimental.courier_tracking.store.repository;

import com.startupheroes_experimental.courier_tracking.store.entity.Store;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface StoreRepository extends JpaRepository<Store, Long> {
}
