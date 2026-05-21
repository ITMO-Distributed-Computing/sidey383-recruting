package ru.sidey383.user.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;
import ru.sidey383.user.dto.LoginRequest;
import ru.sidey383.user.dto.TokenResponse;
import ru.sidey383.user.service.AuthService;

@RestController
@RequestMapping("/auth")
@RequiredArgsConstructor
@Tag(name = "Auth", description = "Authentication")
public class AuthController {

    private final AuthService authService;

    @PostMapping("/login")
    @Operation(summary = "Login and get JWT token")
    public TokenResponse login(@RequestBody LoginRequest request) {
        return new TokenResponse(authService.login(request.getEmail(), request.getPassword()));
    }
}
