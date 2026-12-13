package com.findit.service;

import com.findit.dto.RegistrationDTO;
import com.findit.model.User;
import com.findit.repository.UserRepository;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service
public class UserService {
    private final UserRepository users;
    private final PasswordEncoder encoder;

    public UserService(UserRepository users, PasswordEncoder encoder) {
        this.users = users;
        this.encoder = encoder;
    }

    public User register(RegistrationDTO dto) {
        if (users.existsByEmail(dto.getEmail().trim().toLowerCase())) {
            throw new IllegalArgumentException("An account already exists with this email");
        }
        if (!dto.getPassword().equals(dto.getConfirmPassword())) {
            throw new IllegalArgumentException("Passwords do not match");
        }
        User user = new User();
        user.setFullName(dto.getFullName().trim());
        user.setEmail(dto.getEmail().trim().toLowerCase());
        user.setPhone(dto.getPhone().trim());
        user.setPassword(encoder.encode(dto.getPassword()));
        user.setRole("USER");
        return users.save(user);
    }

    public User findByEmail(String email) {
        return users.findByEmail(email).orElseThrow(() -> new IllegalArgumentException("User not found"));
    }

    public void updateProfile(User user, String fullName, String phone) {
        user.setFullName(fullName.trim());
        user.setPhone(phone.trim());
        users.save(user);
    }

    public void changePassword(User user, String currentPassword, String newPassword) {
        if (!encoder.matches(currentPassword, user.getPassword())) {
            throw new IllegalArgumentException("Current password is incorrect");
        }
        if (newPassword.length() < 8) {
            throw new IllegalArgumentException("New password must be at least 8 characters");
        }
        user.setPassword(encoder.encode(newPassword));
        users.save(user);
    }
}
