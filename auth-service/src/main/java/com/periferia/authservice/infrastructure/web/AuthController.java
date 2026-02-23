package com.periferia.authservice.infrastructure.web;

import com.periferia.authservice.application.AuthService;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@CrossOrigin("*")
@RequestMapping("/api/v1/auth")
public class AuthController {

    private final AuthService authService;

    public AuthController(AuthService authService) {
        this.authService = authService;
    }

    @PostMapping("/login")
    public ResponseEntity<TokenResponse> login(@Valid @RequestBody LoginRequest request) {
        String token = authService.login(request.alias(), request.password());
        return ResponseEntity.ok(new TokenResponse(token));
    }

    public record LoginRequest(
            @NotBlank(message = "El alias es obligatorio") String alias,
            @NotBlank(message = "La contraseña es obligatoria") String password
    ) {}

    public record TokenResponse(String token) {}
}