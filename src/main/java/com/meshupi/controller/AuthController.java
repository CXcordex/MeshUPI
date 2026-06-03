package com.meshupi.controller;

import com.meshupi.dto.RegisterDto;
import com.meshupi.model.Account;
import com.meshupi.model.AccountRepository;
import com.meshupi.model.User;
import com.meshupi.model.UserRepository;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

    private final UserRepository userRepository;
    private final AccountRepository accountRepository;
    private final PasswordEncoder passwordEncoder;

    public AuthController(UserRepository userRepository, AccountRepository accountRepository, PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.accountRepository = accountRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @PostMapping("/register")
    public ResponseEntity<?> register(@RequestBody RegisterDto request) {
        if (userRepository.findByVpa(request.getVpa()).isPresent()) {
            return ResponseEntity.badRequest().body(Map.of("error", "VPA already exists"));
        }

        // Create User
        User user = new User();
        user.setVpa(request.getVpa());
        user.setPassword(passwordEncoder.encode(request.getPassword()));
        user.setName(request.getName());
        userRepository.save(user);

        // Create initial bank account
        Account account = new Account(request.getVpa(), request.getName(), new BigDecimal("1000.00")); // Give 1000 for demo
        accountRepository.save(account);

        return ResponseEntity.ok(Map.of("status", "success", "message", "User registered successfully"));
    }

    @GetMapping("/me")
    public ResponseEntity<?> me() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth != null && auth.isAuthenticated() && !auth.getPrincipal().equals("anonymousUser")) {
            Map<String, Object> resp = new HashMap<>();
            resp.put("vpa", auth.getName());
            
            userRepository.findByVpa(auth.getName()).ifPresent(u -> {
                resp.put("name", u.getName());
            });
            
            return ResponseEntity.ok(resp);
        }
        return ResponseEntity.status(401).body(Map.of("error", "Not authenticated"));
    }
}
