package com.srihitha.music.controller;

import com.srihitha.music.model.User;
import com.srihitha.music.repository.UserRepository;
import org.springframework.http.ResponseEntity;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.web.bind.annotation.*;

import java.time.Instant;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

    private final UserRepository userRepository;
    private final BCryptPasswordEncoder passwordEncoder = new BCryptPasswordEncoder();

    public AuthController(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    public static class RegisterReq {
        public String name;
        public String email;
        public String password;
    }

    @PostMapping("/register")
    public ResponseEntity<?> register(@RequestBody RegisterReq req) {
        if (req == null || req.email == null || req.password == null) {
            return ResponseEntity.badRequest().body("Missing fields");
        }
        if (userRepository.findByEmail(req.email).isPresent()) {
            return ResponseEntity.status(409).body("Email already used");
        }
        User u = new User();
        u.setName(req.name);
        u.setEmail(req.email);
        u.setPassword(passwordEncoder.encode(req.password)); // bcrypt
        u.setCreatedAt(Instant.now());
        userRepository.save(u);
        u.setPassword(null); // don't return password
        return ResponseEntity.ok(u);
    }

    public static class LoginReq {
        public String email;
        public String password;
    }

    @PostMapping("/login")
    public ResponseEntity<?> login(@RequestBody LoginReq req) {
        return userRepository.findByEmail(req.email)
            .map(user -> {
                if (passwordEncoder.matches(req.password, user.getPassword())) {
                    user.setPassword(null);
                    return ResponseEntity.ok(user);
                } else {
                    return ResponseEntity.status(401).body("Invalid credentials");
                }
            })
            .orElse(ResponseEntity.status(404).body("User not found"));
    }
}
