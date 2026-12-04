package com.startupheroes_experimental.courier_tracking.user.repository;

import com.startupheroes_experimental.courier_tracking.user.entity.AppUser;
import com.startupheroes_experimental.courier_tracking.user.entity.Role;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface UserRepository extends JpaRepository<AppUser, Long> {

    Optional<AppUser> findByUsername(String username);

    boolean existsByUsername(String username);

    boolean existsByUsernameAndRoleAndActiveTrueAndCourier_CourierId(
            String username,
            Role role,
            Long courierId
    );
}
