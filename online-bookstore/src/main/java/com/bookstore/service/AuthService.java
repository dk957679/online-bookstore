
package com.bookstore.service;

import com.bookstore.dto.auth.*;
import com.bookstore.entity.AppUser;
import com.bookstore.entity.UserRole;
import com.bookstore.repository.UserRepository;
import com.bookstore.security.JwtService;

import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.AuthenticationException;

import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;

import org.springframework.security.core.Authentication;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.password.PasswordEncoder;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

@Service
public class AuthService {

    private static final Logger log =
            LoggerFactory.getLogger(AuthService.class);

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final AuthenticationManager authenticationManager;
    private final JwtService jwtService;

    public AuthService(
            UserRepository userRepository,
            PasswordEncoder passwordEncoder,
            AuthenticationManager authenticationManager,
            JwtService jwtService) {

        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
        this.authenticationManager = authenticationManager;
        this.jwtService = jwtService;
    }

    // =========================================================
    // 1. CUSTOMER REGISTRATION
    // =========================================================

    @Transactional
    public RegisterResponseDTO register(RegisterRequestDTO dto) {

        String email = dto.email().trim().toLowerCase();
        String mobileNumber = dto.mobileNumber().trim();

        if (userRepository.existsByEmailIgnoreCase(email)) {

            log.warn("Customer registration failed: email already registered.");

            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Email is already registered"
            );
        }

        if (userRepository.existsByMobileNumber(mobileNumber)) {

            log.warn("Customer registration failed: mobile number already registered.");

            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Mobile number is already registered"
            );
        }

        AppUser user = new AppUser();

        user.setName(dto.name().trim());
        user.setEmail(email);
        user.setMobileNumber(mobileNumber);

        // Never store the raw password
        user.setPassword(
                passwordEncoder.encode(dto.password())
        );

        // Public registration always creates a CUSTOMER
        user.setRole(UserRole.CUSTOMER);

        try {

            AppUser savedUser = userRepository.save(user);

            log.info(
                    "Customer registered successfully. userId={}, role={}",
                    savedUser.getId(),
                    savedUser.getRole()
            );

            return new RegisterResponseDTO(
                    savedUser.getId(),
                    savedUser.getName(),
                    savedUser.getEmail(),
                    savedUser.getMobileNumber(),
                    savedUser.getRole()
            );

        } catch (DataIntegrityViolationException exception) {

            // Handles duplicate registrations occurring concurrently
            log.warn("Customer registration failed due to duplicate registration data.");

            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Email or mobile number is already registered"
            );
        }
    }

    // =========================================================
    // 2. CUSTOMER / ADMIN LOGIN
    // =========================================================

    public AuthResponseDTO login(LoginRequestDTO dto) {

        Authentication authentication;

        try {

            authentication = authenticationManager.authenticate(
                    new UsernamePasswordAuthenticationToken(
                            dto.loginId().trim(),
                            dto.password()
                    )
            );

        } catch (AuthenticationException exception) {

            log.warn("Login failed: invalid credentials.");

            throw new ResponseStatusException(
                    HttpStatus.UNAUTHORIZED,
                    "Invalid email/mobile number or password"
            );
        }

        String authenticatedEmail = authentication.getName();

        AppUser appUser = userRepository
                .findByEmailIgnoreCase(authenticatedEmail)
                .orElseThrow(() -> new UsernameNotFoundException(
                        "Authenticated user was not found"
                ));

        UserDetails userDetails =
                (UserDetails) authentication.getPrincipal();

        String token = jwtService.generateToken(userDetails);

        log.info(
                "User login successful. userId={}, role={}",
                appUser.getId(),
                appUser.getRole()
        );

        return new AuthResponseDTO(
                token,
                "Bearer",
                jwtService.getExpirationMs(),
                appUser.getId(),
                appUser.getName(),
                appUser.getEmail(),
                appUser.getRole()
        );
    }
}
