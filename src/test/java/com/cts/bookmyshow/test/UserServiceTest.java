package com.cts.bookmyshow.test;

import com.cts.bookmyshow.model.Role;
import com.cts.bookmyshow.model.User;
import com.cts.bookmyshow.repository.UserRepository;
import com.cts.bookmyshow.service.impl.UserServiceImpl;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.time.LocalDate;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class UserServiceTest {

    @Mock
    private UserRepository userRepo;

    @Mock
    private PasswordEncoder passwordEncoder;

    @InjectMocks
    private UserServiceImpl userService;

    @Test
    void testSaveUser_Success() {
        User rawUser = User.builder()
                .firstName("John")
                .lastName("Doe")
                .email("john@example.com")
                .password("pass")
                .mobile("9876543210")
                .dob(LocalDate.of(1990, 1, 1))
                .address("123 Street")
                .build();

        when(userRepo.findByEmail("john@example.com")).thenReturn(Optional.empty());
        when(passwordEncoder.encode("pass")).thenReturn("encodedPassword");
        when(userRepo.save(any(User.class))).thenAnswer(invocation -> invocation.getArgument(0));

        userService.save(rawUser);

        assertEquals("encodedPassword", rawUser.getPassword());
        assertEquals(Role.ROLE_USER, rawUser.getRole());
    }

    @Test
    void testSaveUser_EmailAlreadyExists() {
        User existingUser = new User();
        when(userRepo.findByEmail("john@example.com")).thenReturn(Optional.of(existingUser));

        User newUser = User.builder()
                .email("john@example.com")
                .password("pass")
                .build();

        assertThrows(IllegalArgumentException.class, () -> userService.save(newUser));
    }

    @Test
    void testFindByEmail_Success() {
        User u = User.builder().email("john@example.com").build();
        when(userRepo.findByEmail("john@example.com")).thenReturn(Optional.of(u));

        User found = userService.findByEmail("john@example.com");

        assertEquals("john@example.com", found.getEmail());
    }

    @Test
    void testFindByEmail_UserNotFound() {
        when(userRepo.findByEmail("missing@example.com")).thenReturn(Optional.empty());

        assertThrows(UsernameNotFoundException.class,
                () -> userService.findByEmail("missing@example.com"));
    }

    @Test
    void testLoadUserByUsername() {
        User u = User.builder()
                .email("john@example.com")
                .password("encodedPassword")
                .role(Role.ROLE_USER)
                .build();

        when(userRepo.findByEmail("john@example.com")).thenReturn(Optional.of(u));

        UserDetails userDetails = userService.loadUserByUsername("john@example.com");

        assertEquals("john@example.com", userDetails.getUsername());
        assertEquals("encodedPassword", userDetails.getPassword());
        assertTrue(userDetails.getAuthorities().stream()
                .anyMatch(auth -> auth.getAuthority().equals("ROLE_USER")));
    }
}
