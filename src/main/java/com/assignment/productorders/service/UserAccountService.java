package com.assignment.productorders.service;

import com.assignment.productorders.dto.CreateUserRequest;
import com.assignment.productorders.dto.SignupRequest;
import com.assignment.productorders.model.AppUser;
import com.assignment.productorders.model.Role;
import com.assignment.productorders.repository.AppUserRepository;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.nio.charset.StandardCharsets;
import java.util.Locale;

@Service
public class UserAccountService {
    private final AppUserRepository users;
    private final PasswordEncoder passwordEncoder;

    public UserAccountService(AppUserRepository users, PasswordEncoder passwordEncoder) {
        this.users = users;
        this.passwordEncoder = passwordEncoder;
    }

    @Transactional
    public AppUser register(SignupRequest request) {
        return create(request.name(), request.email(), request.password(), Role.USER);
    }

    @Transactional
    public AppUser create(CreateUserRequest request) {
        return create(request.name(), request.email(), request.password(), request.role());
    }

    @Transactional(readOnly = true)
    public AppUser findByEmail(String email) {
        return users.findByEmailIgnoreCase(normalizeEmail(email))
                .orElseThrow(() -> new IllegalStateException("User account not found"));
    }

    private AppUser create(String name, String email, String password, Role role) {
        if (password.getBytes(StandardCharsets.UTF_8).length > 72) {
            throw new IllegalStateException("Password must be no more than 72 UTF-8 bytes");
        }
        String normalizedEmail = normalizeEmail(email);
        if (users.existsByEmailIgnoreCase(normalizedEmail)) {
            throw new IllegalStateException("An account with that email already exists");
        }

        AppUser user = new AppUser();
        user.setName(name.trim());
        user.setEmail(normalizedEmail);
        user.setPasswordHash(passwordEncoder.encode(password));
        user.setRole(role);
        return users.save(user);
    }

    public static String normalizeEmail(String email) {
        return email.trim().toLowerCase(Locale.ROOT);
    }
}
