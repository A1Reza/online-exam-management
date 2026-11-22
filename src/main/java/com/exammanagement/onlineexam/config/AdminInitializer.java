package com.exammanagement.onlineexam.config;

import com.exammanagement.onlineexam.entity.Role;
import com.exammanagement.onlineexam.entity.User;
import com.exammanagement.onlineexam.entity.UserStatus;
import com.exammanagement.onlineexam.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;

@Component
@RequiredArgsConstructor
public class AdminInitializer implements ApplicationRunner {
    //ApplicationRunner – Executing code during application startup
    //ApplicationRunner is one of the official Spring Boot methods for executing initialization logic after the Application Context has started.

    private static final String ADMIN_USERNAME = "admin";
    private static final String INITIAL_PASSWORD = "admin";

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    @Override
    @Transactional
    public void run(ApplicationArguments args) {

        Optional<User> existingAdmin =
                userRepository.findByUsername(ADMIN_USERNAME);

        if (existingAdmin.isPresent()) {

            User user = existingAdmin.get();

            if (user.getRole() != Role.ADMIN
                    || user.getStatus() != UserStatus.APPROVED) {

                throw new IllegalStateException(
                        "Reserved admin username must belong to an approved administrator"
                );
            }

            return;
        }

        User admin = new User();

        admin.setFirstName("System");
        admin.setLastName("Administrator");
        admin.setUsername(ADMIN_USERNAME);
        admin.setPasswordHash(
                passwordEncoder.encode(INITIAL_PASSWORD)
        );
        admin.setRole(Role.ADMIN);
        admin.setStatus(UserStatus.APPROVED);

        userRepository.save(admin);
    }
}
