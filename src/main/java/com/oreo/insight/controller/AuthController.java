package com.oreo.insight.controller;

import com.oreo.insight.dto.AuthDTOs;
import com.oreo.insight.service.AuthService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/auth")
@RequiredArgsConstructor
public class AuthController {

    private final AuthService authService;

    @PostMapping("/register")
    public ResponseEntity<?> register(@RequestBody @Validated AuthDTOs.RegisterRequest req) {
        try {
            var res = authService.register(req);
            return ResponseEntity.status(201).body(res);
        } catch (RuntimeException ex) {
            return ResponseEntity.status(409).body(Map.of("error","CONFLICT","message", ex.getMessage()));
        }
    }

    @PostMapping("/login")
    public ResponseEntity<?> login(@RequestBody AuthDTOs.LoginRequest req) {
        try {
            var res = authService.login(req);
            return ResponseEntity.ok(res);
        } catch (RuntimeException ex) {
            return ResponseEntity.status(401).body(Map.of("error","UNAUTHORIZED","message", ex.getMessage()));
        }
    }
}
