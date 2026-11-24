package br.com.erp.ecommerce.modules.auth.dto;

import java.time.Instant;

public record AuthResponse (
        String token,
        String type,
        Instant expiraEm
){
}
