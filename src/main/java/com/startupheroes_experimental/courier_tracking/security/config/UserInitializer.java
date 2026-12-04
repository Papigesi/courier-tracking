package com.startupheroes_experimental.courier_tracking.security.config;

import com.startupheroes_experimental.courier_tracking.user.entity.AppUser;
import com.startupheroes_experimental.courier_tracking.user.entity.Role;
import com.startupheroes_experimental.courier_tracking.user.repository.UserRepository;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.ApplicationRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.password.PasswordEncoder;

@Configuration
public class UserInitializer {

    @Bean
    public ApplicationRunner initializeUsers(
            UserRepository userRepository,
            PasswordEncoder passwordEncoder,
            @Value("${security.admin.password}") String adminPassword,
            @Value("${security.courier.password}") String courierPassword,
            @Value("${security.monitoring.password}") String monitoringPassword) {

        return args -> {
            createUserIfAbsent(
                    userRepository, passwordEncoder,
                    "admin", adminPassword, Role.ADMIN
            );

            createUserIfAbsent(
                    userRepository, passwordEncoder,
                    "courier", courierPassword, Role.COURIER
            );

            createUserIfAbsent(
                    userRepository, passwordEncoder,
                    "monitoring", monitoringPassword, Role.MONITORING
            );
        };
    }

    private void createUserIfAbsent(
            UserRepository repository,
            PasswordEncoder encoder,
            String username,
            String password,
            Role role) {

        if (repository.existsByUsername(username)) {
            return;
        }

        AppUser user = AppUser.builder()
                .username(username)
                .password(encoder.encode(password))
                .role(role)
                .active(true)
                .build();

        repository.save(user);
    }
}