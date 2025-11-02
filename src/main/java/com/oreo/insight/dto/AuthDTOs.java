    package com.oreo.insight.dto;

    import lombok.Data;
    import java.time.Instant;

    public class AuthDTOs {
        @Data
        public static class RegisterRequest {
            private String username;
            private String email;
            private String password;
            private String role; // CENTRAL or BRANCH
            private String branch; // required for BRANCH
        }

        @Data
        public static class RegisterResponse {
            private Long id;
            private String username;
            private String email;
            private String role;
            private String branch;
            private Instant createdAt;
        }

        @Data
        public static class LoginRequest {
            private String username;
            private String password;
        }

        @Data
        public static class LoginResponse {
            private String token;
            private long expiresIn;
            private String role;
            private String branch;
        }
    }
