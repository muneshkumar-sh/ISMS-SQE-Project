package com.isms.backend.user;

import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.context.annotation.Profile;
import org.springframework.core.env.Environment;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

@Component
@Profile("dev")
public class OwnerInitializer implements ApplicationRunner {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final Environment environment;

    public OwnerInitializer(
            UserRepository userRepository,
            PasswordEncoder passwordEncoder,
            Environment environment) {

        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
        this.environment = environment;
    }

    @Override
    public void run(ApplicationArguments args) {

        String username = environment.getProperty("ISMS_OWNER_USERNAME");
        String password = environment.getProperty("ISMS_OWNER_PASSWORD");

        if (username == null || username.isBlank()
                || password == null || password.isBlank()) {
            return;
        }

        if (userRepository.existsByUsername(username)) {
            System.out.println("Owner account already exists.");
            return;
        }

        if (password.length() < 12) {
            throw new IllegalArgumentException(
                    "Initial owner password must contain at least 12 characters."
            );
        }

        User owner = new User(
                "System Owner",
                username,
                passwordEncoder.encode(password),
                Role.OWNER
        );

        userRepository.save(owner);

        System.out.println("Initial OWNER account created successfully.");
    }
}