package com.oreo.insight.service;

import com.oreo.insight.dto.AuthDTOs;
import com.oreo.insight.entity.User;
import com.oreo.insight.repo.UserRepository;
import com.oreo.insight.security.JwtProvider;
import com.oreo.insight.security.Role;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.time.Instant;

@Service
@RequiredArgsConstructor
public class AuthService implements UserDetailsService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtProvider jwtProvider;

    public AuthDTOs.RegisterResponse register(AuthDTOs.RegisterRequest req) {
        if (userRepository.existsByUsername(req.getUsername())) {
            throw new RuntimeException("Username already exists");
        }
        if (userRepository.existsByEmail(req.getEmail())) {
            throw new RuntimeException("Email already exists");
        }
        Role role = "BRANCH".equalsIgnoreCase(req.getRole()) ? Role.ROLE_BRANCH : Role.ROLE_CENTRAL;
        if (role == Role.ROLE_BRANCH && (req.getBranch() == null || req.getBranch().isBlank())) {
            throw new RuntimeException("Branch required for BRANCH role");
        }
        User u = User.builder()
                .username(req.getUsername())
                .email(req.getEmail())
                .password(passwordEncoder.encode(req.getPassword()))
                .role(role)
                .branch(role==Role.ROLE_BRANCH? req.getBranch() : null)
                .createdAt(Instant.now())
                .build();
        User saved = userRepository.save(u);
        AuthDTOs.RegisterResponse r = new AuthDTOs.RegisterResponse();
        r.setId(saved.getId());
        r.setUsername(saved.getUsername());
        r.setEmail(saved.getEmail());
        r.setRole(saved.getRole().name());
        r.setBranch(saved.getBranch());
        r.setCreatedAt(saved.getCreatedAt());
        return r;
    }

    public AuthDTOs.LoginResponse login(AuthDTOs.LoginRequest req) {
        User u = userRepository.findByUsername(req.getUsername())
                .orElseThrow(() -> new RuntimeException("Invalid credentials"));
        if (!passwordEncoder.matches(req.getPassword(), u.getPassword())) {
            throw new RuntimeException("Invalid credentials");
        }
        String token = jwtProvider.generateToken(u.getUsername(), u.getRole().name(), u.getBranch());
        AuthDTOs.LoginResponse res = new AuthDTOs.LoginResponse();
        res.setToken(token);
        res.setExpiresIn(3600);
        res.setRole(u.getRole().name());
        res.setBranch(u.getBranch());
        return res;
    }

    @Override
    public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
        User u = userRepository.findByUsername(username)
                .orElseThrow(() -> new UsernameNotFoundException("User not found"));
        return org.springframework.security.core.userdetails.User
                .withUsername(u.getUsername())
                .password(u.getPassword())
                .authorities(u.getRole().name())
                .build();
    }
}
