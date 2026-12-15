package com.minishop;

import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;
import jakarta.servlet.http.HttpSession;
import jakarta.servlet.http.HttpServletRequest;
import java.util.LinkedHashMap;
import java.util.Map;

@RestController
public class UserController {

    private final UserService userService;

    public UserController(UserService userService) {
        this.userService = userService;
    }

    @PostMapping("/register")
    public User register(@RequestBody User user) {
        user.role = "USER";
        return publicUser(userService.registerUser(user));
    }

    @PostMapping("/login")
    public User login(@RequestBody LoginRequest request,
                      HttpServletRequest servletRequest) {
        if (request == null || request.email() == null || request.password() == null) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Enter your email and password.");
        }
        User user = userService.loginUser(request.email(), request.password());
        if (user == null) {
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Invalid email or password.");
        }
        if (request.portal() != null && !request.portal().equals(user.role)) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN,
                    "This account cannot use this sign-in page.");
        }
        HttpSession session = servletRequest.getSession(true);
        servletRequest.changeSessionId();
        session.setAttribute("userId", user.id);
        session.setAttribute("userRole", user.role);
        session.setAttribute("userName", user.name);
        session.setAttribute("userEmail", user.email);
        return publicUser(user);
    }

    @GetMapping("/api/auth/me")
    public Map<String, Object> currentUser(HttpSession session) {
        if (session.getAttribute("userId") == null) {
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Please log in.");
        }
        Map<String, Object> user = new LinkedHashMap<>();
        user.put("id", session.getAttribute("userId"));
        user.put("name", session.getAttribute("userName"));
        user.put("email", session.getAttribute("userEmail"));
        user.put("role", session.getAttribute("userRole"));
        return user;
    }

    @PostMapping("/api/auth/logout")
    public Map<String, String> logout(HttpSession session) {
        session.invalidate();
        return Map.of("message", "Logged out.");
    }

    private User publicUser(User user) {
        User safeUser = new User();
        safeUser.id = user.id;
        safeUser.name = user.name;
        safeUser.email = user.email;
        safeUser.role = user.role;
        return safeUser;
    }

    public record LoginRequest(String email, String password, String portal) { }
}
