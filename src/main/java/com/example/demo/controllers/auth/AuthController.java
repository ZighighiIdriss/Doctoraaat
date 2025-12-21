package com.example.demo.controllers.auth;

import com.example.demo.models.auth.AuthUser;
import com.example.demo.repositories.auth.AuthUserRepository;
import java.time.LocalDateTime;
import java.util.Optional;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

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