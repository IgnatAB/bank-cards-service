package ru.ignatab.bcs.configuration;

import java.util.UUID;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.password.PasswordEncoder;
import ru.ignatab.bcs.model.entity.User;
import ru.ignatab.bcs.model.enums.UserRole;
import ru.ignatab.bcs.repository.UserRepository;


/**
 * Конфигурационный класс приложения.
 * <p>
 * Содержит бин для инициализации администратора при первом запуске приложения.
 */
@Slf4j
@Configuration
@RequiredArgsConstructor
public class AppConfig {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    @Bean
    public CommandLineRunner initAdmin() {
        return args -> {
            String adminEmail = "admin@example.com";
            if (!userRepository.existsByEmail(adminEmail)) {
                User admin = User.builder()
                    .userId(UUID.randomUUID())
                    .email(adminEmail)
                    .password(
                        passwordEncoder.encode("Admin_123"))
                    .firstName("Admin")
                    .lastName("Admin")
                    .role(UserRole.ADMIN)
                    .build();
                userRepository.save(admin);
                log.info("Admin user created: {}", adminEmail);
            }
        };
    }
}
