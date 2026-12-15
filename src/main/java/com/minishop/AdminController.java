package com.minishop;

import jakarta.servlet.http.HttpSession;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@RestController
public class AdminController {
    private final UserRepository userRepository;
    private final UserService userService;

    public AdminController(UserRepository userRepository, UserService userService) {
        this.userRepository = userRepository;
        this.userService = userService;
    }

    @GetMapping("/admin/users")
    public List<UserSummary> users(HttpSession session) {
        requireAdmin(session);
        return userRepository.findAll().stream()
                .map(user -> new UserSummary(user.id, user.name, user.email, user.role))
                .toList();
    }

    @PostMapping("/admin/register")
    public UserSummary registerAdministrator(@RequestBody AdminRegistration request, HttpSession session) {
        requireAdmin(session);
        if (request == null) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Enter the administrator details.");
        }
        User user = new User();
        user.name = request.name();
        user.email = request.email();
        user.password = request.password();
        User created = userService.registerAdministrator(user);
        return new UserSummary(created.id, created.name, created.email, created.role);
    }

    private void requireAdmin(HttpSession session) {
        if (!"ADMIN".equals(session.getAttribute("userRole"))) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Administrator access required.");
        }
    }

    public record UserSummary(Integer id, String name, String email, String role) { }
    public record AdminRegistration(String name, String email, String password) { }
}
