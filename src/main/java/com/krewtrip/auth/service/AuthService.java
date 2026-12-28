package com.krewtrip.auth.service;

import com.krewtrip.auth.dto.AuthResponse;
import com.krewtrip.auth.dto.LoginRequest;
import com.krewtrip.auth.security.JwtService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class AuthService {

    private final JwtService jwtService;
    private final AuthenticationManager authenticationManager;

    public AuthResponse login(LoginRequest request){
        Authentication auth = authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(
                        request.username(),
                        request.password()
                ));

        String token = jwtService.generateToken(auth.getName());

        return new AuthResponse(token,"Bearer");
    }
}
