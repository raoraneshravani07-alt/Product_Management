package com.assignment.productorders;

import com.assignment.productorders.dto.SignupRequest;
import com.assignment.productorders.model.AppUser;
import com.assignment.productorders.model.Role;
import com.assignment.productorders.repository.AppUserRepository;
import com.assignment.productorders.service.UserAccountService;
import org.junit.jupiter.api.Test;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

class UserAccountServiceTest {
    private final AppUserRepository users = mock(AppUserRepository.class);
    private final BCryptPasswordEncoder passwordEncoder = new BCryptPasswordEncoder();
    private final UserAccountService accounts = new UserAccountService(users, passwordEncoder);

    @Test
    void publicRegistrationCreatesUserWithHashedPassword() {
        when(users.existsByEmailIgnoreCase("alice@example.com")).thenReturn(false);
        when(users.save(any(AppUser.class))).thenAnswer(invocation -> invocation.getArgument(0));

        AppUser created = accounts.register(new SignupRequest(
                "Alice", "Alice@Example.com", "correct-horse-battery"
        ));

        assertEquals(Role.USER, created.getRole());
        assertEquals("alice@example.com", created.getEmail());
        assertNotEquals("correct-horse-battery", created.getPasswordHash());
        assertTrue(passwordEncoder.matches("correct-horse-battery", created.getPasswordHash()));
        verify(users).save(created);
    }

    @Test
    void registrationRejectsAnExistingEmail() {
        when(users.existsByEmailIgnoreCase("alice@example.com")).thenReturn(true);

        assertThrows(IllegalStateException.class, () -> accounts.register(new SignupRequest(
                "Alice", "alice@example.com", "correct-horse-battery"
        )));
        verify(users, never()).save(any(AppUser.class));
    }
}
