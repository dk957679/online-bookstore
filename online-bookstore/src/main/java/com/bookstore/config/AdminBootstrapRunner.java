
package com.bookstore.config;

import com.bookstore.entity.AppUser;
import com.bookstore.entity.UserRole;
import com.bookstore.repository.UserRepository;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

@Component
public class AdminBootstrapRunner implements CommandLineRunner {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    @Value("${app.admin.name:}")
    private String adminName;

    @Value("${app.admin.email:}")
    private String adminEmail;

    @Value("${app.admin.mobile:}")
    private String adminMobile;

    @Value("${app.admin.password:}")
    private String adminPassword;

    public AdminBootstrapRunner(
            UserRepository userRepository,
            PasswordEncoder passwordEncoder) {

        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    public void run(String... args) {

        // Admin bootstrap is optional
        if (adminEmail.isBlank()
                && adminMobile.isBlank()
                && adminPassword.isBlank()) {
            return;
        }

        // If bootstrap is configured, all fields are required
        if (adminName.isBlank()
                || adminEmail.isBlank()
                || adminMobile.isBlank()
                || adminPassword.isBlank()) {

            throw new IllegalStateException(
                    "All Admin bootstrap environment variables are required"
            );
        }

        String email = adminEmail.trim().toLowerCase();
        String mobile = adminMobile.trim();

        // Do not overwrite an existing Admin account
        if (userRepository.existsByEmailIgnoreCase(email)) {
            return;
        }

        if (userRepository.existsByMobileNumber(mobile)) {
            throw new IllegalStateException(
                    "Admin mobile number is already registered"
            );
        }

        AppUser admin = new AppUser();

        admin.setName(adminName.trim());
        admin.setEmail(email);
        admin.setMobileNumber(mobile);
        admin.setPassword(
                passwordEncoder.encode(adminPassword)
        );
        admin.setRole(UserRole.ADMIN);

        userRepository.save(admin);
    }
}
