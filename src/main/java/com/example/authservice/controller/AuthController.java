package com.example.authservice.controller;

import com.example.authservice.model.User;
import com.example.authservice.repository.UserRepository;
import com.example.authservice.service.SessionManager;
import org.springframework.http.ResponseEntity;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/auth")
public class AuthController {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final SessionManager sessionManager;

    public AuthController(UserRepository userRepository,
                          PasswordEncoder passwordEncoder,
                          SessionManager sessionManager) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
        this.sessionManager = sessionManager;
    }

    @GetMapping("/validate")
    public ResponseEntity<?> validate(@RequestHeader("X-Session-Id") String sessionId) {
        SessionManager.SessionData session = sessionManager.getSession(sessionId);

        if (session == null) {
            return ResponseEntity.status(401).body(Map.of("error", "Sessione non valida"));
        }

        return ResponseEntity.ok(Map.of(
                "userId", session.userId(),
                "role", session.role()
        ));
    }

    @PostMapping("/login")
    public ResponseEntity<?> login(@RequestBody Map<String, String> body) {
        String username = body.get("username");
        String password = body.get("password");

        User user = userRepository.findByUsername(username)
                .orElse(null);

        if (user == null || !passwordEncoder.matches(password, user.getPassword())) {
            return ResponseEntity.status(401).body(Map.of("error", "Credenziali non valide"));
        }

        String sessionId = sessionManager.createSession(user.getId(), user.getRole());

        return ResponseEntity.ok(Map.of(
                "sessionId", sessionId,
                "role", user.getRole()
        ));
    }

    @PostMapping("/logout")
    public ResponseEntity<?> logout(@RequestHeader("X-Session-Id") String sessionId) {
        sessionManager.invalidateSession(sessionId);
        return ResponseEntity.ok(Map.of("message", "Logout effettuato"));
    }
}