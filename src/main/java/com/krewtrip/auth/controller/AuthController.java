package com.krewtrip.auth.controller;

import com.krewtrip.auth.dto.AuthResponse;
import com.krewtrip.auth.dto.LoginRequest;
import com.krewtrip.auth.service.AuthService;
import com.krewtrip.user.dto.RegisterRequest;
import com.krewtrip.user.dto.UserResponse;
import com.krewtrip.user.service.UserService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.AuthenticationException;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/auth")
@Validated
public class AuthController {

    private final AuthService authService;
    private final UserService userService;

    @PostMapping("register")
    public ResponseEntity<UserResponse> registerUser(@Valid @RequestBody RegisterRequest request){
        UserResponse registeredUser = userService.registerUser(request);
        return new ResponseEntity<>(registeredUser,HttpStatus.CREATED);
    }

    @PostMapping("login")
    public ResponseEntity<?> login(@Valid @RequestBody LoginRequest loginRequest) {

        try {
            AuthResponse authResponse = authService.login(loginRequest);
            return new ResponseEntity<>(authResponse,HttpStatus.OK);
        }catch (AuthenticationException e){
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body("Invalid username or password, or account is disabled");
        }
    }
}
