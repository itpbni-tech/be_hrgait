package com.hrgait.iar.service;


import com.hrgait.iar.handler.request.AuthenticationRequest;
import com.hrgait.iar.handler.request.InternalRegisterRequest;
import com.hrgait.iar.handler.response.AuthenticationResponse;

/*
 * @author {Riset Inovasi Ekosistem Komputasi - RIEK}
 * Abdur Rahman Wahid - X-Sari
 * +62 813 8522 9903
 * Created 04/12/2026
 */
public interface InternalAuthService {
    AuthenticationResponse registerInternalUser(InternalRegisterRequest request);
    AuthenticationResponse authenticateInternalUser(AuthenticationRequest request);
}
