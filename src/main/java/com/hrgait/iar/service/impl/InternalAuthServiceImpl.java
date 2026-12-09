package com.hrgait.iar.service.impl;


import com.hrgait.iar.handler.request.AuthenticationRequest;
import com.hrgait.iar.handler.request.InternalRegisterRequest;
import com.hrgait.iar.handler.response.AuthenticationResponse;
import com.hrgait.iar.model.User;
import com.hrgait.iar.repository.UserRepository;
import com.hrgait.iar.service.InternalAuthService;
import com.hrgait.iar.service.JwtService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.List;

/*
 * @author {Riset Inovasi Ekosistem Komputasi - RIEK}
 * Abdur Rahman Wahid - X-Sari
 * +62 813 8522 9903
 * Created 04/12/2026
 */
@Service
@RequiredArgsConstructor
public class InternalAuthServiceImpl implements InternalAuthService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;
    private final AuthenticationManager authenticationManager;

    @Override
    public AuthenticationResponse registerInternalUser(InternalRegisterRequest request) {
//
        if (userRepository.existsByUsername(request.getUsername())) {
            throw new RuntimeException("Username sudah terdaftar!");
        }

        User internalUser = User.builder()
                .username(request.getUsername())
                .password(passwordEncoder.encode(request.getPassword()))
                .fullName(request.getFullName())
                .phoneNumber(request.getPhoneNumber())
                .email(request.getEmail())
                .role(request.getRole())
                .build();

        userRepository.save(internalUser);

        String jwtToken = jwtService.generateToken(internalUser);
        return AuthenticationResponse.builder()
                .token(jwtToken)
                .build();
    }

    @Override
    public AuthenticationResponse authenticateInternalUser(AuthenticationRequest request) {
        authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(
                        request.getUsername(),
                        request.getPassword()
                )
        );

        User user = userRepository.findByUsername(request.getUsername())
                .orElseThrow(() -> new RuntimeException("User tidak ditemukan"));

        // Extract daftar role/authority dari entity user
        List<String> roles = user.getAuthorities().stream()
                .map(GrantedAuthority::getAuthority)
                .toList(); // Gunakan .collect(Collectors.toList()) jika Java < 16

        // --- DEBUG LOGGING ---
        System.out.println("DEBUG USERNAME: " + user.getUsername());
        System.out.println("DEBUG ROLES: " + roles);

        String jwtToken = jwtService.generateToken(user);
        return AuthenticationResponse.builder()
                .token(jwtToken)
                .username(user.getUsername())
                .roles(roles)
                .build();
    }
}
