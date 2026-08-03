package com.genc.lmsps.config;

import com.genc.lmsps.entity.AppUser;
import com.genc.lmsps.repository.AppUserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.Set;

/**
 * Creates the default admin user on first startup if it does not already exist.
 *
 * Default credentials:
 *   username: admin123
 *   password: admin123
 *
 * This user has ROLE_ADMIN and ROLE_REGISTRAR so they can create other users.
 * Change the password in a production environment!
 */
@Configuration
@RequiredArgsConstructor
public class BootstrapUserConfig {

    private final AppUserRepository appUserRepository;
    private final PasswordEncoder passwordEncoder;

    @Bean
    public CommandLineRunner ensureDefaultAdminUser() {
        return args -> {
            if (appUserRepository.existsByUsername("admin123")) {
                return; // already exists — skip
            }

            AppUser admin = AppUser.builder()
                    .username("admin123")
                    .password(passwordEncoder.encode("admin123"))
                    .displayName("System Admin")
                    .enabled(true)
                    .authorities(Set.of("ROLE_ADMIN", "ROLE_REGISTRAR"))
                    .build();

            appUserRepository.save(admin);
        };
    }
}

