package com.restaurant.system.config;
import com.restaurant.system.entity.RolesEntity;
import com.restaurant.system.entity.UserEntity;
import com.restaurant.system.enums.roles.RoleUser;
import com.restaurant.system.repository.RoleRepository;
import com.restaurant.system.repository.UserRepository;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.transaction.PlatformTransactionManager;
import org.springframework.transaction.support.TransactionTemplate;

import java.util.HashSet;
import java.util.Set;

@Slf4j
@Configuration
public class DataSeeder {
    @Bean
    public CommandLineRunner seedData(
            UserRepository userRepository,
            RoleRepository roleRepository,
            PasswordEncoder passwordEncoder,
            PlatformTransactionManager txManager,
            @Value("${app.admin.username}") String adminUsername,
            @Value("${app.admin.email}") String adminEmail,
            @Value("${app.admin.password}") String adminPassword
    ) {
        return args -> new TransactionTemplate(txManager).executeWithoutResult(status -> {
            for (RoleUser role: RoleUser.values()) {
                roleRepository.findByName(role)
                        .orElseGet(()-> roleRepository.save(new RolesEntity(role)));
            }
            if (adminPassword == null || adminPassword.isBlank()) {
                log.warn("ADMIN_PASSWORD is not set; admin account seeding is skipped");
                return;
            }
            RolesEntity adminRole = roleRepository.findByName(RoleUser.ADMIN).orElseThrow();
            UserEntity admin = userRepository.findByUsername(adminUsername).orElseGet(UserEntity::new);
            boolean isNew = admin.getId() == null;
            admin.setUsername(adminUsername.trim());
            admin.setEmail(adminEmail.trim());
            admin.setPassword(passwordEncoder.encode(adminPassword.trim()));
            admin.setEnabled(true);
            admin.setLockTime(null);
            if (admin.getDisplayName() == null) {
                admin.setDisplayName(adminUsername.trim());
            }

            Set<RolesEntity> roles = new HashSet<>();
            roles.add(adminRole);
            admin.setRoles(roles);
            userRepository.save(admin);

            log.info("Admin '{}' {}", adminUsername, isNew ? "created" : "repaired");
        });
    }
}
