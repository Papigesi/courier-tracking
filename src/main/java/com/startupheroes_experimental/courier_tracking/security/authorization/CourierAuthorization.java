package com.startupheroes_experimental.courier_tracking.security.authorization;

import com.startupheroes_experimental.courier_tracking.user.entity.Role;
import com.startupheroes_experimental.courier_tracking.user.repository.UserRepository;
import org.springframework.stereotype.Component;

@Component("courierAuthorization")
public class CourierAuthorization {

    private final UserRepository userRepository;

    public CourierAuthorization(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    public boolean owns(String username, Long courierId) {

        if (username == null || courierId == null) {
            return false;
        }

        return userRepository.existsByUsernameAndRoleAndActiveTrueAndCourier_CourierId(
                        username,
                        Role.COURIER,
                        courierId
                );
    }
}