package br.com.erp.ecommerce.modules.user.dto;

import br.com.erp.ecommerce.modules.user.domain.enums.UserRole;

import java.time.Instant;

public record UserResponse(
        Long id,
        String nome,
        String email,
        UserRole userRole,
        Instant criadoEm,
        Instant atualizadoEm
) {
}
