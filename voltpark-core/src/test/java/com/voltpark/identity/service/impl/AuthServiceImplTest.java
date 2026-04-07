package com.voltpark.identity.service.impl;

import com.voltpark.identity.dto.AuthRequest;
import com.voltpark.identity.dto.AuthResponse;
import com.voltpark.identity.dto.UserRegistrationRequest;
import com.voltpark.identity.entity.Role;
import com.voltpark.identity.entity.User;
import com.voltpark.identity.repository.RoleRepository;
import com.voltpark.identity.repository.UserRepository;
import com.voltpark.identity.service.JwtService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class AuthServiceImplTest {

    @Mock
    private UserRepository userRepository;

    @Mock
    private RoleRepository roleRepository;

    @Mock
    private PasswordEncoder passwordEncoder;

    @Mock
    private JwtService jwtService;

    @Mock
    private AuthenticationManager authenticationManager;

    @InjectMocks
    private AuthServiceImpl authService;

    private UserRegistrationRequest registrationRequest;
    private AuthRequest authRequest;
    private Role defaultRole;
    private User mockUser;

    @BeforeEach
    void setUp() {
        defaultRole = new Role(1L, "USER");

        registrationRequest = new UserRegistrationRequest();
        registrationRequest.setName("Jane Doe");
        registrationRequest.setEmail("jane@example.com");
        registrationRequest.setPassword("securePassword");

        authRequest = new AuthRequest();
        authRequest.setEmail("jane@example.com");
        authRequest.setPassword("securePassword");

        mockUser = User.builder()
                .name("Jane Doe")
                .email("jane@example.com")
                .passwordHash("hashedPassword123")
                .status("ACTIVE")
                .build();
    }

    @Test
    void register_Success() {
        // Arrange
        when(roleRepository.findByRoleName("USER")).thenReturn(Optional.of(defaultRole));
        when(passwordEncoder.encode(anyString())).thenReturn("hashedPassword123");
        when(userRepository.save(any(User.class))).thenReturn(mockUser);
        when(jwtService.generateToken(any(User.class))).thenReturn("mocked.jwt.token");

        // Act
        AuthResponse response = authService.register(registrationRequest);

        // Assert
        assertNotNull(response);
        assertEquals("Jane Doe", response.getName());
        assertEquals("jane@example.com", response.getEmail());
        assertEquals("mocked.jwt.token", response.getToken());

        verify(roleRepository, times(1)).findByRoleName("USER");
        verify(passwordEncoder, times(1)).encode("securePassword");
        verify(userRepository, times(1)).save(any(User.class));
        verify(jwtService, times(1)).generateToken(any(User.class));
    }

    @Test
    void register_FailsWhenDefaultRoleMissing() {
        // Arrange
        when(roleRepository.findByRoleName("USER")).thenReturn(Optional.empty());

        // Act & Assert
        RuntimeException exception = assertThrows(RuntimeException.class, () -> {
            authService.register(registrationRequest);
        });

        assertEquals("Default Role USER not found. Database not seeded.", exception.getMessage());
        verify(userRepository, never()).save(any(User.class));
    }

    @Test
    void login_Success() {
        // Arrange
        when(userRepository.findByEmail("jane@example.com")).thenReturn(Optional.of(mockUser));
        when(jwtService.generateToken(mockUser)).thenReturn("mocked.login.token");
        
        // Let authenticate pass successfully without throwing exception
        when(authenticationManager.authenticate(any(UsernamePasswordAuthenticationToken.class)))
                .thenReturn(null);

        // Act
        AuthResponse response = authService.login(authRequest);

        // Assert
        assertNotNull(response);
        assertEquals("jane@example.com", response.getEmail());
        assertEquals("mocked.login.token", response.getToken());

        verify(authenticationManager, times(1)).authenticate(any(UsernamePasswordAuthenticationToken.class));
        verify(userRepository, times(1)).findByEmail("jane@example.com");
        verify(jwtService, times(1)).generateToken(mockUser);
    }
}
