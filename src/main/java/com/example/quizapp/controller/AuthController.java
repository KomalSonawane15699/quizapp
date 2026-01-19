package com.example.quizapp.controller;

import com.example.quizapp.entity.Role;
import com.example.quizapp.entity.User;
import com.example.quizapp.repository.RoleRepository;
import com.example.quizapp.repository.UserRepository;

import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.web.bind.annotation.*;

import java.util.Optional;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

    private final UserRepository userRepo;
    private final RoleRepository roleRepo;
    private final BCryptPasswordEncoder encoder;

    public AuthController(UserRepository userRepo,
                          RoleRepository roleRepo,
                          BCryptPasswordEncoder encoder) {
        this.userRepo = userRepo;
        this.roleRepo = roleRepo;
        this.encoder = encoder;
    }

    // ================= REGISTER =================
@PostMapping("/register")
public String register(@RequestBody User user) {

    if (userRepo.findByEmail(user.getEmail()).isPresent()) {
        return "Email already registered";
    }

    Role role = roleRepo.findByName("USER");

    user.setRole(role); // 🔥 THIS IS CRITICAL
    user.setPassword(encoder.encode(user.getPassword()));

    userRepo.save(user);
    return "User registered successfully";
}


    // ================= LOGIN =================
    @PostMapping("/login")
    public String login(@RequestBody User loginRequest) {

        Optional<User> optionalUser = userRepo.findByEmail(loginRequest.getEmail());

        if (optionalUser.isEmpty()) {
            return "Invalid email or password";
        }

        User user = optionalUser.get();

        // Match raw password with encrypted password
        if (!encoder.matches(loginRequest.getPassword(), user.getPassword())) {
            return "Invalid email or password";
        }

        return "Login successful for user: " + user.getEmail();
    }
}
