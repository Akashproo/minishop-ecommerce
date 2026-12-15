package com.minishop;

import org.springframework.stereotype.Service;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

@Service
public class UserService {

    private final UserRepository userRepository;

    public UserService(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    public User registerUser(User user) {
        return registerUserWithRole(user, "USER");
    }

    public User registerAdministrator(User user) {
        return registerUserWithRole(user, "ADMIN");
    }

    private User registerUserWithRole(User user, String role) {
        if (user.name == null || user.name.isBlank() || user.email == null || user.email.isBlank()
                || user.password == null || user.password.length() < 8) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                    "Name and email are required; password must be at least 8 characters.");
        }
        user.email = user.email.trim().toLowerCase(java.util.Locale.ROOT);
        if (userRepository.existsByEmailIgnoreCase(user.email)) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "An account with this email already exists.");
        }
        user.password = PasswordHasher.hash(user.password);
        user.role = role;
        return userRepository.save(user);
    }

    public User loginUser(String email, String password) {

        if (email == null || password == null) return null;
        User user = userRepository.findByEmailIgnoreCase(email.trim());

        if (user != null && (PasswordHasher.matches(password, user.password)
                || java.util.Objects.equals(user.password, password))) {
            if (!user.password.startsWith("pbkdf2$")) {
                user.password = PasswordHasher.hash(password);
                userRepository.save(user);
            }
            return user;
        }

        return null;
    }
}
