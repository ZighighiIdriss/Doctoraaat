package com.example.demo.controllers.auth;

import java.time.LocalDateTime;
import java.util.Optional;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.example.demo.models.auth.AuthUser;
import com.example.demo.repositories.auth.AuthUserRepository;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

    private final AuthUserRepository authUserRepository;

    public AuthController(AuthUserRepository authUserRepository) {
        this.authUserRepository = authUserRepository;
    }

    public static class RegisterRequest {
        public String email;
        public String password;
        public String username;
        public String firstName;
        public String lastName;
    }

    // Dans AuthController.java
public static class LoginRequest {
    public String email;
    public String password;
}

@PostMapping("/login")
public ResponseEntity<?> login(@RequestBody LoginRequest req) {
    Optional<AuthUser> user = authUserRepository.findByEmail(req.email);
    if (user.isPresent() && user.get().getPassword().equals(req.password)) {
        // En test simple, on renvoie l'utilisateur
        AuthUser u = user.get();
        u.setPassword(null);
        return ResponseEntity.ok(u);
    }
    return ResponseEntity.status(401).body("Identifiants incorrects");
}

    @PostMapping("/register")
    public ResponseEntity<?> register(@RequestBody RegisterRequest req) {
        try {
            if (req == null || req.email == null || req.password == null) {
                return ResponseEntity.badRequest().body("email and password required");
            }
            Optional<AuthUser> exists = authUserRepository.findByEmail(req.email);
            if (exists.isPresent()) return ResponseEntity.badRequest().body("email already in use");

            AuthUser u = new AuthUser();
            u.setEmail(req.email);
            u.setPassword(req.password);
            u.setUsername(req.username != null ? req.username : req.email);
            u.setFirstName(req.firstName);
            u.setLastName(req.lastName);
            u.setIsActive(true);
            u.setIsStaff(false);
            u.setIsSuperuser(false);
            u.setDateJoined(LocalDateTime.now());

            AuthUser saved = authUserRepository.save(u);
            // avoid returning password
            saved.setPassword(null);
            return ResponseEntity.ok(saved);
        } catch (Exception e) {
            e.printStackTrace(); // Pour voir l'erreur dans les logs
            return ResponseEntity.status(500).body("Error: " + e.getMessage());
        }
    }
}