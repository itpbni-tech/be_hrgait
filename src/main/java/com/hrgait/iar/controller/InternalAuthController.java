package com.hrgait.iar.controller;


import com.hrgait.iar.handler.request.AuthenticationRequest;
import com.hrgait.iar.handler.request.InternalRegisterRequest;
import com.hrgait.iar.handler.response.AuthenticationResponse;
import com.hrgait.iar.service.InternalAuthService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

/*
 * @author {Riset Inovasi Ekosistem Komputasi - RIEK}
 * Abdur Rahman Wahid - X-Sari
 * +62 813 8522 9903
 * Created 08/12/2026
 */
@RestController
@RequestMapping("/api/v1/auth")
@RequiredArgsConstructor
@CrossOrigin(origins = "*")
public class InternalAuthController {

    private final InternalAuthService internalAuthService;

    // Hanya ADMIN yang bisa mendaftarkan user
    @PostMapping("/register")
//    @PreAuthorize("hasAuthority('ROLE_ADMIN')")
    public ResponseEntity<AuthenticationResponse> registerInternal(
            @Valid @RequestBody InternalRegisterRequest request) {
        return ResponseEntity.ok(internalAuthService.registerInternalUser(request));
    }

    // Endpoint login terbuka
    @PostMapping("/login")
    public ResponseEntity<AuthenticationResponse> loginInternal(
            @Valid @RequestBody AuthenticationRequest request) {
        AuthenticationResponse response = internalAuthService.authenticateInternalUser(request);
        return ResponseEntity.ok(response);
    }
}
