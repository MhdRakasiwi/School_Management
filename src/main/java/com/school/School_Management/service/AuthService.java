package com.school.School_Management.service;

import com.school.School_Management.domain.dto.AuthRequest;
import com.school.School_Management.domain.dto.AuthResponse;
import com.school.School_Management.domain.dto.RegistrationRequest;
import com.school.School_Management.domain.entity.User;
import com.school.School_Management.repository.UserRepository;
import com.school.School_Management.security.JwtUtils;
import lombok.RequiredArgsConstructor;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class AuthService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtUtils jwtUtils;
    private final AuthenticationManager authenticationManager;

    public AuthResponse login(AuthRequest request) {
        authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(request.getUsername(), request.getPassword())
        );
        String token = jwtUtils.generateToken(request.getUsername());
        return AuthResponse.builder()
                .access_token(token)
                .token_type("Bearer")
                .expired_at(jwtUtils.getExpirationDate(token))
                .build();
    }

    @Transactional
    public void register(RegistrationRequest request) {
        if (userRepository.findByUsername(request.getUsername()).isPresent()) {
            throw new RuntimeException("Username already exists");
        }
        User user = User.builder()
                .username(request.getUsername())
                .password(passwordEncoder.encode(request.getPassword()))
                .role(request.getRole() != null ? request.getRole() : "ROLE_USER")
                .build();
        userRepository.save(user);
    }
}
