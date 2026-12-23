package com.diploma.diploma_backend.auth;

import com.diploma.diploma_backend.auth.dto.AuthResponse;
import com.diploma.diploma_backend.auth.dto.LoginRequest;
import com.diploma.diploma_backend.common.exception.ApiException;
import com.diploma.diploma_backend.user.User;
import com.diploma.diploma_backend.user.UserRepository;
import com.diploma.diploma_backend.user.dto.UserResponse;
import io.jsonwebtoken.Claims;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.OffsetDateTime;
import java.time.ZoneOffset;

@Service
@RequiredArgsConstructor
public class AuthService {

    private final AuthenticationManager authenticationManager;
    private final UserRepository userRepository;
    private final JwtService jwtService;
    private final RevokedTokenRepository revokedTokenRepository;

    @Transactional(readOnly = true)
    public AuthResponse login(LoginRequest request) {
        String email = request.email().trim().toLowerCase();
        authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(email, request.password())
        );

        User user = userRepository.findByEmailIgnoreCase(email)
                .orElseThrow(() -> new ApiException(HttpStatus.UNAUTHORIZED, "Invalid credentials"));

        String token = jwtService.generateToken(user);
        return new AuthResponse(token, "Bearer", UserResponse.from(user));
    }

    @Transactional
    public void logout(String authorizationHeader) {
        if (authorizationHeader == null || !authorizationHeader.startsWith("Bearer ")) {
            return;
        }
        String token = authorizationHeader.substring(7);
        Claims claims = jwtService.parseClaims(token);
        String jti = claims.getId();
        if (jti != null && !revokedTokenRepository.existsByTokenJti(jti)) {
            OffsetDateTime expiresAt = claims.getExpiration().toInstant().atOffset(ZoneOffset.UTC);
            revokedTokenRepository.save(RevokedToken.builder()
                    .tokenJti(jti)
                    .expiresAt(expiresAt)
                    .revokedAt(OffsetDateTime.now(ZoneOffset.UTC))
                    .build());
        }
    }

    @Transactional(readOnly = true)
    public UserResponse currentUser(String email) {
        User user = userRepository.findByEmailIgnoreCase(email)
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "User not found"));
        return UserResponse.from(user);
    }
}
