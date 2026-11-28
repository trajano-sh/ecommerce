package br.com.erp.ecommerce.modules.auth.controller;

import br.com.erp.ecommerce.modules.auth.dto.AuthRequest;
import br.com.erp.ecommerce.modules.auth.dto.AuthResponse;
import br.com.erp.ecommerce.modules.auth.dto.UserRequest;
import br.com.erp.ecommerce.modules.auth.service.AuthService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/v1/auth")
public class AuthController {
    private final AuthService authService;

    @PostMapping("/login")
    public ResponseEntity<AuthResponse> login(@RequestBody @Valid AuthRequest request){
        return ResponseEntity.ok(authService.login(request));
    }

    @PostMapping("/registrar")
    public ResponseEntity<Void> register(@RequestBody @Valid UserRequest request){
        authService.register(request);
        return ResponseEntity.noContent().build();
    }
}
