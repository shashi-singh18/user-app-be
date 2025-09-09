package com.example.userapp.bootstrap;

import com.example.userapp.entity.User;
import com.example.userapp.repository.UserRepository;
import com.example.userapp.security.Role;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import java.util.Set;

@Component
public class DataInitializer implements CommandLineRunner {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    public DataInitializer(UserRepository userRepository, PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    public void run(String... args) throws Exception {
        if (userRepository.count() == 0) {
            User admin = User.builder()
                    .name("Super Admin")
                    .email("admin@example.com")
                    .age(30)
                    .password(passwordEncoder.encode("admin123"))
                    .roles(Set.of(Role.ADMIN, Role.SUPERUSER))
                    .build();
            userRepository.save(admin);
            System.out.println("Default admin created: admin@example.com / admin123");
        }
    }
}

