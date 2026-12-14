package com.zodexele.sadaqah.controller;

import com.zodexele.sadaqah.model.User;
import com.zodexele.sadaqah.repository.UserRepository;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.*;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.util.Map;
import java.util.Optional;

@RestController
@RequestMapping("/api/users")
public class UserController {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final String adminRegisterKey;

    public UserController(UserRepository userRepository,
                          PasswordEncoder passwordEncoder,
                          @Value("${sadaqah.admin-register-key:}") String adminRegisterKey) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
        this.adminRegisterKey = adminRegisterKey;
    }

    @PostMapping("/register")
    public ResponseEntity<?> registerStaff(
            @RequestHeader(value = "X-Admin-Key", required = false) String adminKey,
            @RequestBody RegisterRequest request) {

        if (!isValidAdminKey(adminKey)) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).body(Map.of("error", "Not allowed"));
        }
        if (isBlank(request.email()) || isBlank(request.password()) || isBlank(request.fullName())) {
            return ResponseEntity.badRequest().body(Map.of("error", "fullName, email, and password are required"));
        }

        String email = request.email().trim().toLowerCase();
        if (userRepository.existsByEmail(email)) {
            return ResponseEntity.status(HttpStatus.CONFLICT).body(Map.of("error", "Email already registered"));
        }

        User user = new User();
        user.setFullName(request.fullName().trim());
        user.setEmail(email);
        user.setPasswordHash(passwordEncoder.encode(request.password()));
        User saved = userRepository.save(user);

        return ResponseEntity.status(HttpStatus.CREATED).body(Map.of(
                "id", saved.getId(),
                "fullName", saved.getFullName(),
                "email", saved.getEmail(),
                "createdAt", saved.getCreatedAt().toString()));
    }

    @PostMapping("/login")
    public ResponseEntity<?> loginStaff(@RequestBody LoginRequest request) {
        if (isBlank(request.email()) || isBlank(request.password())) {
            return ResponseEntity.badRequest().body(Map.of("error", "email and password are required"));
        }

        Optional<User> userOpt = userRepository.findByEmail(request.email().trim().toLowerCase());
        if (userOpt.isEmpty() || !passwordEncoder.matches(request.password(), userOpt.get().getPasswordHash())) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(Map.of("error", "Invalid credentials"));
        }

        User user = userOpt.get();
        return ResponseEntity.ok(Map.of(
                "message", "Login successful",
                "id", user.getId(),
                "fullName", user.getFullName(),
                "email", user.getEmail()));
    }

    private boolean isValidAdminKey(String provided) {
        if (adminRegisterKey == null || adminRegisterKey.isBlank() || provided == null) {
            return false;
        }
        return MessageDigest.isEqual(
                adminRegisterKey.getBytes(StandardCharsets.UTF_8),
                provided.getBytes(StandardCharsets.UTF_8));
    }

    private static boolean isBlank(String s) {
        return s == null || s.isBlank();
    }

    public record RegisterRequest(String fullName, String email, String password) {
    }

    public record LoginRequest(String email, String password) {
    }
}
