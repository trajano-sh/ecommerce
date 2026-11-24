package br.com.erp.ecommerce.modules.auth.mapper;

import br.com.erp.ecommerce.modules.auth.dto.AuthResponse;
import org.springframework.stereotype.Component;

import java.time.Duration;
import java.time.Instant;

@Component
public class AuthMapper {
    public AuthResponse fromEntity(String token){
        return new AuthResponse(
                token,
                "Bearer",
                Instant.now().plus(Duration.ofHours(2))
        );
    }
}
