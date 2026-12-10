
package com.bookstore.service;

import com.bookstore.dto.auth.AuthResponseDTO;
import com.bookstore.dto.auth.LoginRequestDTO;
import com.bookstore.dto.auth.RegisterRequestDTO;
import com.bookstore.entity.AppUser;
import com.bookstore.entity.UserRole;
import com.bookstore.repository.UserRepository;
import com.bookstore.security.JwtService;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.server.ResponseStatusException;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class AuthServiceTest {

    @Mock
    private UserRepository userRepository;

    @Mock
    private PasswordEncoder passwordEncoder;

    @Mock
    private AuthenticationManager authenticationManager;

    @Mock
    private JwtService jwtService;

    @InjectMocks
    private AuthService authService;


    // 1. Successful customer registration

    @Test
    void registerCustomerSuccessfully() {

        RegisterRequestDTO request = new RegisterRequestDTO(
                "Test Customer",
                "customer@example.com",
                "9876543210",
                "Password123!"
        );

        when(userRepository.existsByEmailIgnoreCase(
                "customer@example.com")).thenReturn(false);

        when(userRepository.existsByMobileNumber(
                "9876543210")).thenReturn(false);

        when(passwordEncoder.encode("Password123!"))
                .thenReturn("encoded-password");

        AppUser savedUser = mock(AppUser.class);

        when(userRepository.save(any(AppUser.class)))
                .thenReturn(savedUser);

        var response = authService.register(request);

        ArgumentCaptor<AppUser> captor =
                ArgumentCaptor.forClass(AppUser.class);

        verify(userRepository).save(captor.capture());

        AppUser capturedUser = captor.getValue();

        assertNotNull(response);
        assertEquals("Test Customer", capturedUser.getName());
        assertEquals("customer@example.com", capturedUser.getEmail());
        assertEquals("9876543210", capturedUser.getMobileNumber());
        assertEquals("encoded-password", capturedUser.getPassword());
        assertEquals(UserRole.CUSTOMER, capturedUser.getRole());

        verify(passwordEncoder).encode("Password123!");
    }


    // 2. Duplicate email registration

    @Test
    void registerShouldRejectDuplicateEmail() {

        RegisterRequestDTO request = new RegisterRequestDTO(
                "Test Customer",
                "customer@example.com",
                "9876543210",
                "Password123!"
        );

        when(userRepository.existsByEmailIgnoreCase(
                "customer@example.com")).thenReturn(true);

        ResponseStatusException exception =
                assertThrows(
                        ResponseStatusException.class,
                        () -> authService.register(request)
                );

        assertEquals(
                HttpStatus.CONFLICT.value(),
                exception.getStatusCode().value()
        );

        verify(userRepository, never()).save(any(AppUser.class));
    }


    // 3. Successful login and JWT generation

    @Test
    void loginShouldReturnJwtSuccessfully() {

        LoginRequestDTO request = new LoginRequestDTO(
                "customer@example.com",
                "Password123!"
        );

        UserDetails userDetails = User.withUsername(
                        "customer@example.com"
                )
                .password("encoded-password")
                .roles("CUSTOMER")
                .build();

        Authentication authentication = mock(Authentication.class);

        when(authenticationManager.authenticate(
                any(UsernamePasswordAuthenticationToken.class)
        )).thenReturn(authentication);

        when(authentication.getName())
                .thenReturn("customer@example.com");

        when(authentication.getPrincipal())
                .thenReturn(userDetails);

        AppUser appUser = mock(AppUser.class);

        when(userRepository.findByEmailIgnoreCase(
                "customer@example.com"))
                .thenReturn(Optional.of(appUser));

        when(appUser.getId()).thenReturn(1L);
        when(appUser.getName()).thenReturn("Test Customer");
        when(appUser.getEmail()).thenReturn("customer@example.com");
        when(appUser.getRole()).thenReturn(UserRole.CUSTOMER);

        when(jwtService.generateToken(userDetails))
                .thenReturn("test.jwt.token");

        when(jwtService.getExpirationMs())
                .thenReturn(86400000L);

        AuthResponseDTO response = authService.login(request);

        assertNotNull(response);
        assertEquals("test.jwt.token", response.token());
        assertEquals("Bearer", response.tokenType());
        assertEquals(86400000L, response.expiresIn());
        assertEquals(1L, response.userId());
        assertEquals("Test Customer", response.name());
        assertEquals("customer@example.com", response.email());
        assertEquals(UserRole.CUSTOMER, response.role());

        verify(jwtService).generateToken(userDetails);
    }


    // 4. Invalid login credentials

    @Test
    void loginShouldRejectInvalidCredentials() {

        LoginRequestDTO request = new LoginRequestDTO(
                "customer@example.com",
                "WrongPassword123"
        );

        when(authenticationManager.authenticate(
                any(UsernamePasswordAuthenticationToken.class)
        )).thenThrow(new BadCredentialsException("Invalid credentials"));

        ResponseStatusException exception =
                assertThrows(
                        ResponseStatusException.class,
                        () -> authService.login(request)
                );

        assertEquals(
                HttpStatus.UNAUTHORIZED.value(),
                exception.getStatusCode().value()
        );

        verify(userRepository, never())
                .findByEmailIgnoreCase(anyString());

        verify(jwtService, never()).generateToken(any());
    }
}
