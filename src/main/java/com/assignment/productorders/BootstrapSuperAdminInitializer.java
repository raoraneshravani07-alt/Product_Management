package com.assignment.productorders;

import com.assignment.productorders.model.AppUser;
import com.assignment.productorders.model.Role;
import com.assignment.productorders.repository.AppUserRepository;
import com.assignment.productorders.service.UserAccountService;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

import java.nio.charset.StandardCharsets;

@Component
public class BootstrapSuperAdminInitializer implements ApplicationRunner {
    private static final Logger logger = LoggerFactory.getLogger(BootstrapSuperAdminInitializer.class);
    private final AppUserRepository users;
    private final PasswordEncoder passwordEncoder;
    private final String email;
    private final String password;

    public BootstrapSuperAdminInitializer(
            AppUserRepository users,
            PasswordEncoder passwordEncoder,
            @Value("${BOOTSTRAP_SUPER_ADMIN_EMAIL:}") String email,
            @Value("${BOOTSTRAP_SUPER_ADMIN_PASSWORD:}") String password
    ) {
        this.users = users;
        this.passwordEncoder = passwordEncoder;
        this.email = email.trim();
        this.password = password;
    }

    @Override
    public void run(ApplicationArguments args) {
        if (email.isBlank() && password.isBlank()) {
            logger.warn("No bootstrap super admin configured. Set BOOTSTRAP_SUPER_ADMIN_EMAIL and "
                    + "BOOTSTRAP_SUPER_ADMIN_PASSWORD to create the first privileged account.");
            return;
        }
        if (email.isBlank() || password.isBlank() || password.length() < 8
                || password.getBytes(StandardCharsets.UTF_8).length > 72) {
            throw new IllegalStateException(
                    "Set both BOOTSTRAP_SUPER_ADMIN_EMAIL and BOOTSTRAP_SUPER_ADMIN_PASSWORD "
                            + "with a password between 8 and 72 UTF-8 bytes.");
        }

        users.findByEmailIgnoreCase(UserAccountService.normalizeEmail(email)).ifPresentOrElse(user -> {
            if (user.getPasswordHash() == null) {
                user.setPasswordHash(passwordEncoder.encode(password));
                user.setRole(Role.SUPER_ADMIN);
                users.save(user);
            } else if (user.getRole() != Role.SUPER_ADMIN) {
                throw new IllegalStateException("The bootstrap email already belongs to a non-super-admin account.");
            }
        }, () -> {
            AppUser user = new AppUser();
            user.setName("Super Admin");
            user.setEmail(UserAccountService.normalizeEmail(email));
            user.setPasswordHash(passwordEncoder.encode(password));
            user.setRole(Role.SUPER_ADMIN);
            users.save(user);
        });
    }
}
