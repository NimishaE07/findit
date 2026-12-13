package com.findit.config;

import com.findit.model.User;
import com.findit.repository.UserRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.password.PasswordEncoder;

@Configuration
public class DataSeeder {
    @Bean
    CommandLineRunner seedConfiguredAdmin(UserRepository users, PasswordEncoder encoder,
                                           @Value("${findit.admin.email:}") String email,
                                           @Value("${findit.admin.password:}") String password) {
        return args -> {
            if (email.isBlank() || password.isBlank()) return;
            if (users.findByEmail(email).isEmpty()) {
                User admin = new User();
                admin.setFullName("FindIt Administrator");
                admin.setEmail(email.trim().toLowerCase());
                admin.setPhone("0000000000");
                admin.setPassword(encoder.encode(password));
                admin.setRole("ADMIN");
                users.save(admin);
            }
        };
    }
}
